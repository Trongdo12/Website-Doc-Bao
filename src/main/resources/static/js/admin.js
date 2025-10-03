// Admin JavaScript for NewsPortal

document.addEventListener('DOMContentLoaded', function() {
    // Enhanced delete confirmation
    const deleteButtons = document.querySelectorAll('form[action*="/delete"] button[type="submit"]');
    deleteButtons.forEach(button => {
        button.addEventListener('click', function(e) {
            e.preventDefault();
            const form = this.closest('form');
            const itemType = getItemTypeFromURL(form.action);
            const itemName = this.closest('tr')?.querySelector('td:nth-child(2)')?.textContent?.trim() || itemType;

            showModernConfirmDialog(
                'Xác nhận xóa',
                `Bạn có chắc chắn muốn xóa ${itemType} "${itemName}"? Hành động này không thể hoàn tác.`,
                'Xóa',
                'Hủy',
                () => form.submit()
            );
        });

        // Remove original onsubmit handler
        const form = button.closest('form');
        if (form) {
            form.removeAttribute('onsubmit');
        }
    });

    // Rich text editor for content areas
    const contentTextareas = document.querySelectorAll('#content, #description');
    contentTextareas.forEach(textarea => {
        enhanceTextarea(textarea);
    });

    // Auto-save draft functionality
    const articleForm = document.querySelector('form[action*="/articles"]');
    if (articleForm) {
        initAutoSave(articleForm);
    }

    // Table sorting
    initTableSorting();

    // Bulk actions
    initBulkActions();

    // Image preview
    initImagePreview();

    // Form validation enhancement
    enhanceFormValidation();
});

function getItemTypeFromURL(url) {
    if (url.includes('/articles/')) return 'bài viết';
    if (url.includes('/categories/')) return 'danh mục';
    if (url.includes('/users/')) return 'người dùng';
    return 'mục';
}

function enhanceTextarea(textarea) {
    // Add toolbar
    const toolbar = document.createElement('div');
    toolbar.className = 'editor-toolbar';
    toolbar.innerHTML = `
        <button type="button" data-action="bold" title="Bold"><strong>B</strong></button>
        <button type="button" data-action="italic" title="Italic"><em>I</em></button>
        <button type="button" data-action="underline" title="Underline"><u>U</u></button>
        <button type="button" data-action="link" title="Insert Link">🔗</button>
        <button type="button" data-action="image" title="Insert Image">🖼️</button>
    `;

    // Style toolbar
    toolbar.style.cssText = `
        display: flex;
        gap: 5px;
        padding: 10px;
        background-color: #f8f9fa;
        border: 1px solid #ddd;
        border-bottom: none;
        border-radius: 4px 4px 0 0;
    `;

    toolbar.querySelectorAll('button').forEach(btn => {
        btn.style.cssText = `
            padding: 5px 10px;
            border: 1px solid #ccc;
            background: white;
            cursor: pointer;
            border-radius: 3px;
        `;

        btn.addEventListener('click', function() {
            handleToolbarAction(this.dataset.action, textarea);
        });
    });

    textarea.parentNode.insertBefore(toolbar, textarea);
    textarea.style.borderRadius = '0 0 4px 4px';
}

function handleToolbarAction(action, textarea) {
    const start = textarea.selectionStart;
    const end = textarea.selectionEnd;
    const selectedText = textarea.value.substring(start, end);
    let replacement = '';

    switch (action) {
        case 'bold':
            replacement = `<strong>${selectedText || 'text'}</strong>`;
            break;
        case 'italic':
            replacement = `<em>${selectedText || 'text'}</em>`;
            break;
        case 'underline':
            replacement = `<u>${selectedText || 'text'}</u>`;
            break;
        case 'link':
            const url = prompt('Nhập URL:', 'https://');
            if (url) {
                replacement = `<a href="${url}">${selectedText || 'link text'}</a>`;
            }
            break;
        case 'image':
            const imgUrl = prompt('Nhập URL hình ảnh:', 'https://');
            if (imgUrl) {
                replacement = `<img src="${imgUrl}" alt="${selectedText || 'image'}" style="max-width: 100%;">`;
            }
            break;
    }

    if (replacement) {
        textarea.value = textarea.value.substring(0, start) + replacement + textarea.value.substring(end);
        textarea.focus();
        textarea.setSelectionRange(start + replacement.length, start + replacement.length);
    }
}

function initAutoSave(form) {
    const autoSaveKey = 'newsportal_draft_' + window.location.pathname;

    // Load saved draft
    const savedDraft = localStorage.getItem(autoSaveKey);
    if (savedDraft) {
        const draftData = JSON.parse(savedDraft);
        const confirmRestore = confirm('Tìm thấy bản nháp đã lưu. Bạn có muốn khôi phục?');

        if (confirmRestore) {
            Object.keys(draftData).forEach(key => {
                const field = form.querySelector(`[name="${key}"]`);
                if (field) {
                    field.value = draftData[key];
                }
            });
        } else {
            localStorage.removeItem(autoSaveKey);
        }
    }

    // Auto-save every 30 seconds
    setInterval(() => {
        const formData = new FormData(form);
        const draftData = {};

        for (let [key, value] of formData.entries()) {
            if (value.trim()) {
                draftData[key] = value;
            }
        }

        if (Object.keys(draftData).length > 0) {
            localStorage.setItem(autoSaveKey, JSON.stringify(draftData));
            showAutoSaveIndicator();
        }
    }, 30000);

    // Clear draft on successful submit
    form.addEventListener('submit', () => {
        localStorage.removeItem(autoSaveKey);
    });
}

function showAutoSaveIndicator() {
    const indicator = document.getElementById('autosave-indicator') || createAutoSaveIndicator();
    indicator.textContent = `Đã lưu nháp lúc ${new Date().toLocaleTimeString()}`;
    indicator.style.opacity = '1';

    setTimeout(() => {
        indicator.style.opacity = '0.5';
    }, 2000);
}

function createAutoSaveIndicator() {
    const indicator = document.createElement('div');
    indicator.id = 'autosave-indicator';
    indicator.style.cssText = `
        position: fixed;
        top: 70px;
        right: 20px;
        background: #2ecc71;
        color: white;
        padding: 10px 15px;
        border-radius: 4px;
        font-size: 12px;
        z-index: 1000;
        opacity: 0;
        transition: opacity 0.3s;
    `;
    document.body.appendChild(indicator);
    return indicator;
}

function initTableSorting() {
    const tables = document.querySelectorAll('.admin-table');

    tables.forEach(table => {
        const headers = table.querySelectorAll('th');
        headers.forEach((header, index) => {
            if (header.textContent.trim() && index < headers.length - 1) { // Don't make action column sortable
                header.style.cursor = 'pointer';
                header.style.userSelect = 'none';
                header.addEventListener('click', () => sortTable(table, index));
            }
        });
    });
}

function sortTable(table, columnIndex) {
    const tbody = table.querySelector('tbody');
    const rows = Array.from(tbody.querySelectorAll('tr'));

    const sorted = rows.sort((a, b) => {
        const aText = a.cells[columnIndex].textContent.trim();
        const bText = b.cells[columnIndex].textContent.trim();

        // Try to parse as numbers first
        const aNum = parseFloat(aText);
        const bNum = parseFloat(bText);

        if (!isNaN(aNum) && !isNaN(bNum)) {
            return aNum - bNum;
        }

        return aText.localeCompare(bText);
    });

    sorted.forEach(row => tbody.appendChild(row));
}

function initBulkActions() {
    const tables = document.querySelectorAll('.admin-table');

    tables.forEach(table => {
        // Add select all checkbox
        const headerRow = table.querySelector('thead tr');
        if (headerRow) {
            const selectAllCell = document.createElement('th');
            selectAllCell.innerHTML = '<input type="checkbox" id="select-all">';
            headerRow.insertBefore(selectAllCell, headerRow.firstChild);

            // Add individual checkboxes
            const bodyRows = table.querySelectorAll('tbody tr');
            bodyRows.forEach(row => {
                const selectCell = document.createElement('td');
                selectCell.innerHTML = '<input type="checkbox" class="row-select">';
                row.insertBefore(selectCell, row.firstChild);
            });

            // Handle select all
            const selectAllCheckbox = table.querySelector('#select-all');
            selectAllCheckbox.addEventListener('change', function() {
                const rowCheckboxes = table.querySelectorAll('.row-select');
                rowCheckboxes.forEach(checkbox => {
                    checkbox.checked = this.checked;
                });
                updateBulkActions();
            });

            // Handle individual selections
            table.addEventListener('change', function(e) {
                if (e.target.classList.contains('row-select')) {
                    updateBulkActions();
                }
            });
        }
    });
}

function updateBulkActions() {
    const selectedRows = document.querySelectorAll('.row-select:checked');

    // Create or update bulk action bar
    let bulkBar = document.getElementById('bulk-actions');
    if (!bulkBar && selectedRows.length > 0) {
        bulkBar = createBulkActionBar();
        document.querySelector('.admin-content').appendChild(bulkBar);
    }

    if (bulkBar) {
        if (selectedRows.length > 0) {
            bulkBar.style.display = 'block';
            bulkBar.querySelector('.selected-count').textContent = selectedRows.length;
        } else {
            bulkBar.style.display = 'none';
        }
    }
}

function createBulkActionBar() {
    const bar = document.createElement('div');
    bar.id = 'bulk-actions';
    bar.style.cssText = `
        position: fixed;
        bottom: 20px;
        left: 50%;
        transform: translateX(-50%);
        background: white;
        padding: 15px 20px;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        display: none;
        z-index: 1000;
    `;

    bar.innerHTML = `
        <span class="selected-count">0</span> mục được chọn
        <button type="button" class="btn btn-danger btn-sm" onclick="bulkDelete()">Xóa</button>
        <button type="button" class="btn btn-outline btn-sm" onclick="clearSelection()">Bỏ chọn</button>
    `;

    return bar;
}

function bulkDelete() {
    const selectedRows = document.querySelectorAll('.row-select:checked');
    showModernConfirmDialog(
        'Xác nhận xóa hàng loạt',
        `Bạn có chắc chắn muốn xóa ${selectedRows.length} mục đã chọn? Hành động này không thể hoàn tác.`,
        'Xóa tất cả',
        'Hủy',
        () => {
            // Implementation would depend on server-side bulk delete endpoint
            showToast('Chức năng xóa hàng loạt sẽ được phát triển trong phiên bản tiếp theo.', 'info');
        }
    );
}

function clearSelection() {
    document.querySelectorAll('.row-select, #select-all').forEach(checkbox => {
        checkbox.checked = false;
    });
    updateBulkActions();
}

function initImagePreview() {
    const imageUrlInputs = document.querySelectorAll('input[id="imageUrl"]');

    imageUrlInputs.forEach(input => {
        const preview = document.createElement('div');
        preview.className = 'image-preview';
        preview.style.cssText = `
            margin-top: 10px;
            max-width: 300px;
            display: none;
        `;

        input.parentNode.appendChild(preview);

        input.addEventListener('input', function() {
            const url = this.value.trim();
            if (url && isValidImageUrl(url)) {
                preview.innerHTML = `<img src="${url}" style="max-width: 100%; border-radius: 4px; border: 1px solid #ddd;">`;
                preview.style.display = 'block';
            } else {
                preview.style.display = 'none';
            }
        });

        // Trigger on page load if there's already a value
        if (input.value) {
            input.dispatchEvent(new Event('input'));
        }
    });
}

function isValidImageUrl(url) {
    return /\.(jpg|jpeg|png|gif|webp)$/i.test(url) || url.includes('image');
}

function enhanceFormValidation() {
    const forms = document.querySelectorAll('.admin-form');

    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            const slugField = form.querySelector('#slug');
            if (slugField && !isValidSlug(slugField.value)) {
                e.preventDefault();
                alert('Slug chỉ được chứa chữ cái thường, số và dấu gạch ngang');
                slugField.focus();
                return;
            }

            // Show loading state
            const submitButton = form.querySelector('button[type="submit"]');
            if (submitButton) {
                submitButton.disabled = true;
                submitButton.textContent = 'Đang xử lý...';
            }
        });
    });
}

function isValidSlug(slug) {
    return /^[a-z0-9-]+$/.test(slug);
}

function showModernConfirmDialog(title, message, confirmText, cancelText, onConfirm) {
    // Create modern modal dialog
    const modal = document.createElement('div');
    modal.className = 'confirm-modal';
    modal.innerHTML = `
        <div class="confirm-modal-overlay"></div>
        <div class="confirm-modal-content">
            <h3>${title}</h3>
            <p>${message}</p>
            <div class="confirm-modal-actions">
                <button class="btn btn-outline cancel-btn">${cancelText}</button>
                <button class="btn btn-danger confirm-btn">${confirmText}</button>
            </div>
        </div>
    `;

    // Add styles if not exists
    if (!document.querySelector('#confirm-modal-styles')) {
        const style = document.createElement('style');
        style.id = 'confirm-modal-styles';
        style.textContent = `
            .confirm-modal {
                position: fixed;
                top: 0;
                left: 0;
                right: 0;
                bottom: 0;
                z-index: 10000;
                display: flex;
                align-items: center;
                justify-content: center;
            }
            .confirm-modal-overlay {
                position: absolute;
                top: 0;
                left: 0;
                right: 0;
                bottom: 0;
                background: rgba(0, 0, 0, 0.5);
                backdrop-filter: blur(5px);
            }
            .confirm-modal-content {
                background: white;
                border-radius: var(--radius-xl);
                padding: var(--space-2xl);
                max-width: 400px;
                width: 90%;
                box-shadow: var(--shadow-2xl);
                position: relative;
                animation: modalSlideIn 0.3s ease-out;
            }
            @keyframes modalSlideIn {
                from {
                    opacity: 0;
                    transform: translateY(-20px) scale(0.95);
                }
                to {
                    opacity: 1;
                    transform: translateY(0) scale(1);
                }
            }
            .confirm-modal-content h3 {
                margin: 0 0 var(--space-lg) 0;
                color: var(--gray-800);
            }
            .confirm-modal-content p {
                margin: 0 0 var(--space-xl) 0;
                color: var(--gray-600);
                line-height: 1.6;
            }
            .confirm-modal-actions {
                display: flex;
                gap: var(--space-md);
                justify-content: flex-end;
            }
        `;
        document.head.appendChild(style);
    }

    document.body.appendChild(modal);

    // Event listeners
    modal.querySelector('.cancel-btn').addEventListener('click', () => {
        document.body.removeChild(modal);
    });

    modal.querySelector('.confirm-btn').addEventListener('click', () => {
        onConfirm();
        document.body.removeChild(modal);
    });

    modal.querySelector('.confirm-modal-overlay').addEventListener('click', () => {
        document.body.removeChild(modal);
    });

    // Focus the confirm button
    setTimeout(() => {
        modal.querySelector('.confirm-btn').focus();
    }, 100);
}

// Simple toast notification
function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    toast.style.cssText = `
        position: fixed;
        top: 20px;
        right: 20px;
        background: ${type === 'success' ? '#48bb78' : type === 'error' ? '#e53e3e' : type === 'info' ? '#3182ce' : 'var(--primary)'};
        color: white;
        padding: var(--space-md) var(--space-lg);
        border-radius: var(--radius-lg);
        box-shadow: var(--shadow-lg);
        z-index: 10000;
        animation: toastSlideIn 0.3s ease-out;
    `;

    if (!document.querySelector('#toast-styles')) {
        const style = document.createElement('style');
        style.id = 'toast-styles';
        style.textContent = `
            @keyframes toastSlideIn {
                from {
                    opacity: 0;
                    transform: translateX(100%);
                }
                to {
                    opacity: 1;
                    transform: translateX(0);
                }
            }
        `;
        document.head.appendChild(style);
    }

    document.body.appendChild(toast);

    setTimeout(() => {
        toast.style.animation = 'toastSlideIn 0.3s ease-out reverse';
        setTimeout(() => {
            if (toast.parentNode) {
                document.body.removeChild(toast);
            }
        }, 300);
    }, 3000);
}