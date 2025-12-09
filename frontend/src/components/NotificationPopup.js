import React, { useEffect } from 'react';
import './NotificationPopup.css';

const NotificationPopup = ({ notification, onClose }) => {
  useEffect(() => {
    const timer = setTimeout(() => {
      onClose();
    }, 5000); // Auto-close after 5 seconds

    return () => clearTimeout(timer);
  }, [onClose]);

  const getTypeClass = (type) => {
    switch (type) {
      case 'SUCCESS': return 'popup-success';
      case 'INFO': return 'popup-info';
      case 'WARNING': return 'popup-warning';
      case 'ERROR': return 'popup-error';
      default: return 'popup-info';
    }
  };

  if (!notification) return null;

  return (
    <div className={`notification-popup ${getTypeClass(notification.type)}`}>
      <div className="popup-content">
        <h4>{notification.title}</h4>
        <p>{notification.message}</p>
      </div>
      <button className="popup-close" onClick={onClose}>×</button>
    </div>
  );
};

export default NotificationPopup;

