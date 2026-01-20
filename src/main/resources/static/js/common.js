/**
 * ERP Demo - 共用 JavaScript
 */

$(document).ready(function() {
    // 側邊欄切換
    $('#sidebarToggle').on('click', function() {
        $('#sidebar').toggleClass('collapsed');
        $('#content').toggleClass('expanded');
    });

    // 響應式側邊欄
    if ($(window).width() < 992) {
        $('#sidebar').addClass('collapsed');
        $('#content').addClass('expanded');
    }

    $(window).resize(function() {
        if ($(window).width() < 992) {
            $('#sidebar').addClass('collapsed');
            $('#content').addClass('expanded');
        } else {
            $('#sidebar').removeClass('collapsed');
            $('#content').removeClass('expanded');
        }
    });

    // 保持子選單展開狀態
    var currentPath = window.location.pathname;
    $('.submenu a').each(function() {
        var href = $(this).attr('href');
        if (currentPath.indexOf(href) === 0) {
            $(this).addClass('active');
            $(this).closest('.submenu').addClass('show');
        }
    });

    // 刪除確認
    $('.btn-delete').on('click', function(e) {
        if (!confirm('確定要刪除嗎？此操作無法復原。')) {
            e.preventDefault();
        }
    });

    // 表單驗證
    $('form.needs-validation').on('submit', function(e) {
        if (!this.checkValidity()) {
            e.preventDefault();
            e.stopPropagation();
        }
        $(this).addClass('was-validated');
    });

    // CSRF Token 設定 (for AJAX)
    var csrfToken = $('meta[name="_csrf"]').attr('content');
    var csrfHeader = $('meta[name="_csrf_header"]').attr('content');

    if (csrfToken && csrfHeader) {
        $.ajaxSetup({
            beforeSend: function(xhr) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        });
    }

    // 自動隱藏訊息
    setTimeout(function() {
        $('.alert-dismissible').fadeOut('slow');
    }, 5000);

    // 載入中效果
    $('form').on('submit', function() {
        var $btn = $(this).find('button[type="submit"]');
        $btn.prop('disabled', true);
        $btn.html('<span class="spinner-border spinner-border-sm" role="status"></span> 處理中...');
    });

    // 表格全選
    $('#selectAll').on('change', function() {
        $('.row-checkbox').prop('checked', $(this).prop('checked'));
    });

    // 數字格式化
    $('.format-number').each(function() {
        var value = parseFloat($(this).text());
        if (!isNaN(value)) {
            $(this).text(value.toLocaleString());
        }
    });

    // 貨幣格式化
    $('.format-currency').each(function() {
        var value = parseFloat($(this).text());
        if (!isNaN(value)) {
            $(this).text('$' + value.toLocaleString(undefined, {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }));
        }
    });

    // 日期格式化
    $('.format-date').each(function() {
        var date = new Date($(this).text());
        if (!isNaN(date.getTime())) {
            $(this).text(date.toLocaleDateString('zh-TW'));
        }
    });

    // Tooltip 初始化
    var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });

    // Popover 初始化
    var popoverTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="popover"]'));
    popoverTriggerList.map(function (popoverTriggerEl) {
        return new bootstrap.Popover(popoverTriggerEl);
    });
});

/**
 * 顯示成功訊息
 * @param {string} message - 訊息內容
 */
function showSuccess(message) {
    showAlert('success', message);
}

/**
 * 顯示錯誤訊息
 * @param {string} message - 訊息內容
 */
function showError(message) {
    showAlert('danger', message);
}

/**
 * 顯示警告訊息
 * @param {string} message - 訊息內容
 */
function showWarning(message) {
    showAlert('warning', message);
}

/**
 * 顯示訊息
 * @param {string} type - 訊息類型 (success, danger, warning, info)
 * @param {string} message - 訊息內容
 */
function showAlert(type, message) {
    var alertHtml = '<div class="alert alert-' + type + ' alert-dismissible fade show" role="alert">' +
        message +
        '<button type="button" class="btn-close" data-bs-dismiss="alert"></button>' +
        '</div>';

    $('.main-content').prepend(alertHtml);

    setTimeout(function() {
        $('.alert').first().fadeOut('slow', function() {
            $(this).remove();
        });
    }, 5000);
}

/**
 * 確認對話框
 * @param {string} message - 確認訊息
 * @param {function} callback - 確認後的回調函數
 */
function confirmAction(message, callback) {
    if (confirm(message)) {
        callback();
    }
}

/**
 * AJAX 刪除
 * @param {string} url - 刪除 API URL
 * @param {function} onSuccess - 成功回調
 */
function ajaxDelete(url, onSuccess) {
    $.ajax({
        url: url,
        type: 'DELETE',
        success: function(response) {
            showSuccess('刪除成功');
            if (onSuccess) {
                onSuccess(response);
            }
        },
        error: function(xhr) {
            showError('刪除失敗: ' + (xhr.responseJSON?.message || '未知錯誤'));
        }
    });
}
