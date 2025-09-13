function setupNotifications(userId) {
    const eventSource = new EventSource(`/api/notifications/subscribe?userId=${userId}`);
    
    eventSource.onopen = function(event) {
        console.log('알림 서비스에 연결되었습니다.');
        showToast('실시간 알림이 활성화되었습니다.', 'success');
    };
    
    eventSource.onmessage = function(event) {
        console.log('알림 수신:', event.data);
        showNotification(event.data);
    };
    
    eventSource.addEventListener('notification', function(event) {
        showNotification(event.data);
        // 읽지 않은 공지사항 목록 새로고침
        loadUnreadNotices();
    });
    
    eventSource.onerror = function(event) {
        console.error('알림 연결 오류:', event);
        showToast('알림 서비스 연결에 문제가 발생했습니다.', 'error');
    };
    
    return eventSource;
}

function showNotification(message) {
    // 브라우저 알림
    if (Notification.permission === 'granted') {
        new Notification('새 공지사항', {
            body: message,
            icon: '/icon.png',
            badge: '/badge.png'
        });
    }
    
    // 페이지 내 토스트 알림
    showToast(message, 'info');
}

function showToast(message, type = 'info') {
    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.textContent = message;
    
    document.body.appendChild(toast);
    
    setTimeout(() => {
        toast.classList.add('show');
    }, 100);
    
    setTimeout(() => {
        toast.classList.remove('show');
        setTimeout(() => {
            document.body.removeChild(toast);
        }, 300);
    }, 3000);
}

// 알림 권한 요청
function requestNotificationPermission() {
    if ('Notification' in window && Notification.permission === 'default') {
        Notification.requestPermission().then(permission => {
            if (permission === 'granted') {
                console.log('알림 권한이 허용되었습니다.');
            }
        });
    }
}

// 페이지 로드시 알림 설정
document.addEventListener('DOMContentLoaded', function() {
    requestNotificationPermission();

    // 사용자 로그인 후 알림 서비스 연결
    if (typeof USER_ID !== 'undefined') {
        window.notificationService = setupNotifications(USER_ID);
    }
});
