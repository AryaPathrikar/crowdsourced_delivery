import React, { useState, useEffect, useRef } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Navbar from './components/Navbar';
import NotificationSidebar from './components/NotificationSidebar';
import NotificationPopup from './components/NotificationPopup';
import Login from './pages/Login';
import Register from './pages/Register';
import CustomerDashboard from './pages/CustomerDashboard';
import CommuterDashboard from './pages/CommuterDashboard';
import { useNotifications } from './hooks/useNotifications';
import './App.css';

function AppContent() {
  const { isAuthenticated } = useAuth();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [currentPopup, setCurrentPopup] = useState(null);
  const previousUnreadIdsRef = useRef(new Set());
  const { unreadCount, loadUnreadNotifications } = useNotifications();

  useEffect(() => {
    if (!isAuthenticated) {
      previousUnreadIdsRef.current.clear();
      setCurrentPopup(null);
      return;
    }

    const checkNewNotifications = async () => {
      try {
        const unread = await loadUnreadNotifications();
        if (unread.length > 0) {
          // Find new notifications that weren't shown before
          const newNotifications = unread.filter(n => !previousUnreadIdsRef.current.has(n.id));
          if (newNotifications.length > 0) {
            // Show popup for the most recent new notification
            const latestNew = newNotifications[0];
            setCurrentPopup(latestNew);
            // Update the ref with all current unread notification IDs
            previousUnreadIdsRef.current = new Set(unread.map(n => n.id));
          }
        }
      } catch (error) {
        console.error('Error checking notifications:', error);
      }
    };

    // Check for new notifications every 5 seconds (more frequent for better UX)
    const interval = setInterval(checkNewNotifications, 5000);
    checkNewNotifications(); // Check immediately

    return () => clearInterval(interval);
  }, [isAuthenticated, loadUnreadNotifications]);

  return (
    <div className="App">
      <Navbar 
        onNotificationClick={isAuthenticated ? () => setSidebarOpen(true) : null}
        unreadCount={unreadCount}
      />
      <div className="container">
        <Routes>
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route
            path="/customer"
            element={
              <ProtectedRoute allowedRoles={['CUSTOMER']}>
                <CustomerDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/commuter"
            element={
              <ProtectedRoute allowedRoles={['COMMUTER']}>
                <CommuterDashboard />
              </ProtectedRoute>
            }
          />
          <Route path="/" element={<Navigate to="/login" replace />} />
        </Routes>
      </div>
      
      {isAuthenticated && (
        <>
          <NotificationSidebar 
            isOpen={sidebarOpen} 
            onClose={() => setSidebarOpen(false)} 
          />
          {currentPopup && (
            <NotificationPopup 
              notification={currentPopup}
              onClose={() => setCurrentPopup(null)}
            />
          )}
        </>
      )}
    </div>
  );
}

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppContent />
      </Router>
    </AuthProvider>
  );
}

export default App;

