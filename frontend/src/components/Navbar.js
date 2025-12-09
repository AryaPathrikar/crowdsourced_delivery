import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

const Navbar = ({ onNotificationClick, unreadCount }) => {
  const { user, logout, isAuthenticated } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const getDashboardLink = () => {
    if (!user) return null;
    
    if (user.role === 'CUSTOMER') {
      return <Link to="/customer">Dashboard</Link>;
    } else if (user.role === 'COMMUTER') {
      return <Link to="/commuter">Dashboard</Link>;
    }
    return null;
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/" className="navbar-brand">
          🚚 Crowd Delivery
        </Link>
        <div className="navbar-links">
          {isAuthenticated ? (
            <>
              {getDashboardLink()}
              {onNotificationClick && (
                <button 
                  className="notification-bell-btn" 
                  onClick={onNotificationClick}
                  title="Notifications"
                >
                  🔔
                  {unreadCount > 0 && (
                    <span className="notification-badge">{unreadCount}</span>
                  )}
                </button>
              )}
              <span className="navbar-user">Welcome, {user.name} ({user.role})</span>
              <button onClick={handleLogout} className="btn btn-secondary">
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;

