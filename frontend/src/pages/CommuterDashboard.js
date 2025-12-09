import React, { useState, useEffect } from 'react';
import { commuterAPI } from '../services/api';
import DeliveryMap from '../components/DeliveryMap';
import { geocodingService } from '../services/geocodingService';

const CommuterDashboard = () => {
  const [openDeliveries, setOpenDeliveries] = useState([]);
  const [myDeliveries, setMyDeliveries] = useState([]);
  const [activeTab, setActiveTab] = useState('open');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [expandedDelivery, setExpandedDelivery] = useState(null);
  const [deliveryDistances, setDeliveryDistances] = useState({});

  useEffect(() => {
    loadData();
  }, []);

  useEffect(() => {
    // Calculate distances for all deliveries
    const calculateDistances = async () => {
      const distances = {};
      const allDeliveries = [...openDeliveries, ...myDeliveries];
      
      for (const delivery of allDeliveries) {
        try {
          const pickup = await geocodingService.geocode(delivery.pickupLocation);
          await new Promise(resolve => setTimeout(resolve, 1000)); // Rate limit
          const drop = await geocodingService.geocode(delivery.dropLocation);
          const distance = geocodingService.calculateDistance(
            pickup.lat, pickup.lng, drop.lat, drop.lng
          );
          const eta = geocodingService.calculateETA(distance);
          distances[delivery.id] = { distance, eta };
        } catch (error) {
          console.error(`Error calculating distance for delivery ${delivery.id}:`, error);
        }
      }
      setDeliveryDistances(distances);
    };

    if (openDeliveries.length > 0 || myDeliveries.length > 0) {
      calculateDistances();
    }
  }, [openDeliveries, myDeliveries]);

  const loadData = async () => {
    setLoading(true);
    try {
      const [openResponse, myResponse] = await Promise.all([
        commuterAPI.getOpenDeliveries(),
        commuterAPI.getMyDeliveries(),
      ]);
      setOpenDeliveries(openResponse.data);
      setMyDeliveries(myResponse.data);
    } catch (error) {
      setError('Failed to load deliveries');
      console.error('Error loading deliveries:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleAccept = async (deliveryId) => {
    try {
      await commuterAPI.acceptDelivery(deliveryId);
      setError('');
      loadData();
    } catch (error) {
      setError(error.response?.data?.error || 'Failed to accept delivery');
    }
  };

  const handleStatusUpdate = async (deliveryId, newStatus) => {
    try {
      await commuterAPI.updateDeliveryStatus(deliveryId, newStatus);
      setError('');
      loadData();
    } catch (error) {
      setError(error.response?.data?.error || 'Failed to update status');
    }
  };

  const getStatusBadgeClass = (status) => {
    return `status-badge status-${status.toLowerCase().replace('_', '-')}`;
  };

  const getNextStatus = (currentStatus) => {
    switch (currentStatus) {
      case 'ASSIGNED':
        return 'PICKED_UP';
      case 'PICKED_UP':
        return 'DELIVERED';
      default:
        return null;
    }
  };

  if (loading) {
    return <div className="loading">Loading deliveries...</div>;
  }

  return (
    <div className="container">
      <div style={{ marginTop: '40px' }}>
        <h1 style={{ color: 'white', marginBottom: '30px' }}>Commuter Dashboard</h1>

        {error && (
          <div className="card" style={{ marginBottom: '20px', background: '#fee2e2', border: '2px solid #ef4444' }}>
            <div className="error-message">{error}</div>
          </div>
        )}

        <div className="card" style={{ marginBottom: '20px' }}>
          <div style={{ display: 'flex', gap: '10px', borderBottom: '2px solid #e5e7eb', marginBottom: '20px' }}>
            <button
              className={`btn ${activeTab === 'open' ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => setActiveTab('open')}
              style={{ borderRadius: '5px 5px 0 0', margin: 0 }}
            >
              Open Deliveries ({openDeliveries.length})
            </button>
            <button
              className={`btn ${activeTab === 'my' ? 'btn-primary' : 'btn-secondary'}`}
              onClick={() => setActiveTab('my')}
              style={{ borderRadius: '5px 5px 0 0', margin: 0 }}
            >
              My Deliveries ({myDeliveries.length})
            </button>
          </div>

          {activeTab === 'open' && (
            <div>
              <h2>Available Deliveries</h2>
              {openDeliveries.length === 0 ? (
                <div className="empty-state">
                  <h3>No open deliveries</h3>
                  <p>Check back later for new delivery opportunities!</p>
                </div>
              ) : (
                openDeliveries.map((delivery) => (
                  <div key={delivery.id} className="delivery-card">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'start' }}>
                      <div>
                        <h3>Delivery #{delivery.id}</h3>
                        <span className={getStatusBadgeClass(delivery.status)}>
                          {delivery.status}
                        </span>
                      </div>
                      <div style={{ textAlign: 'right' }}>
                        <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#10b981' }}>
                          ${delivery.price}
                        </div>
                      </div>
                    </div>
                    
                    <div className="delivery-info">
                      <div className="info-item">
                        <span className="info-label">Pickup</span>
                        <span className="info-value">{delivery.pickupLocation}</span>
                      </div>
                      <div className="info-item">
                        <span className="info-label">Drop</span>
                        <span className="info-value">{delivery.dropLocation}</span>
                      </div>
                      {deliveryDistances[delivery.id] && (
                        <>
                          <div className="info-item">
                            <span className="info-label">Distance</span>
                            <span className="info-value">
                              {deliveryDistances[delivery.id].distance.toFixed(2)} km
                            </span>
                          </div>
                          <div className="info-item">
                            <span className="info-label">ETA</span>
                            <span className="info-value">
                              {deliveryDistances[delivery.id].eta} minutes
                            </span>
                          </div>
                        </>
                      )}
                      <div className="info-item">
                        <span className="info-label">Customer</span>
                        <span className="info-value">{delivery.customerName}</span>
                      </div>
                      <div className="info-item">
                        <span className="info-label">Created</span>
                        <span className="info-value">
                          {new Date(delivery.createdAt).toLocaleString()}
                        </span>
                      </div>
                    </div>
                    
                    <div style={{ marginTop: '15px', display: 'flex', gap: '10px' }}>
                      <button
                        className="btn btn-secondary"
                        onClick={() => setExpandedDelivery(
                          expandedDelivery === delivery.id ? null : delivery.id
                        )}
                      >
                        {expandedDelivery === delivery.id ? 'Hide Map' : 'Show Map'}
                      </button>
                      <button
                        className="btn btn-success"
                        onClick={() => handleAccept(delivery.id)}
                      >
                        Accept Delivery
                      </button>
                    </div>
                    
                    {expandedDelivery === delivery.id && (
                      <div style={{ marginTop: '20px' }}>
                        <DeliveryMap
                          pickupLocation={delivery.pickupLocation}
                          dropLocation={delivery.dropLocation}
                          deliveryId={delivery.id}
                          pickupLat={delivery.pickupLat}
                          pickupLng={delivery.pickupLng}
                          dropLat={delivery.dropLat}
                          dropLng={delivery.dropLng}
                        />
                      </div>
                    )}
                  </div>
                ))
              )}
            </div>
          )}

          {activeTab === 'my' && (
            <div>
              <h2>My Accepted Deliveries</h2>
              {myDeliveries.length === 0 ? (
                <div className="empty-state">
                  <h3>No deliveries yet</h3>
                  <p>Accept deliveries from the "Open Deliveries" tab to get started!</p>
                </div>
              ) : (
                myDeliveries.map((delivery) => {
                  const nextStatus = getNextStatus(delivery.status);
                  return (
                    <div key={delivery.id} className="delivery-card">
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'start' }}>
                        <div>
                          <h3>Delivery #{delivery.id}</h3>
                          <span className={getStatusBadgeClass(delivery.status)}>
                            {delivery.status}
                          </span>
                        </div>
                        <div style={{ textAlign: 'right' }}>
                          <div style={{ fontSize: '24px', fontWeight: 'bold', color: '#667eea' }}>
                            ${delivery.price}
                          </div>
                        </div>
                      </div>
                      
                      <div className="delivery-info">
                        <div className="info-item">
                          <span className="info-label">Pickup</span>
                          <span className="info-value">{delivery.pickupLocation}</span>
                        </div>
                        <div className="info-item">
                          <span className="info-label">Drop</span>
                          <span className="info-value">{delivery.dropLocation}</span>
                        </div>
                        {deliveryDistances[delivery.id] && (
                          <>
                            <div className="info-item">
                              <span className="info-label">Distance</span>
                              <span className="info-value">
                                {deliveryDistances[delivery.id].distance.toFixed(2)} km
                              </span>
                            </div>
                            <div className="info-item">
                              <span className="info-label">ETA</span>
                              <span className="info-value">
                                {deliveryDistances[delivery.id].eta} minutes
                              </span>
                            </div>
                          </>
                        )}
                        <div className="info-item">
                          <span className="info-label">Customer</span>
                          <span className="info-value">{delivery.customerName}</span>
                        </div>
                        {delivery.assignedAt && (
                          <div className="info-item">
                            <span className="info-label">Assigned</span>
                            <span className="info-value">
                              {new Date(delivery.assignedAt).toLocaleString()}
                            </span>
                          </div>
                        )}
                        {delivery.pickedUpAt && (
                          <div className="info-item">
                            <span className="info-label">Picked Up</span>
                            <span className="info-value">
                              {new Date(delivery.pickedUpAt).toLocaleString()}
                            </span>
                          </div>
                        )}
                        {delivery.deliveredAt && (
                          <div className="info-item">
                            <span className="info-label">Delivered</span>
                            <span className="info-value">
                              {new Date(delivery.deliveredAt).toLocaleString()}
                            </span>
                          </div>
                        )}
                      </div>
                      
                      <div style={{ marginTop: '15px', display: 'flex', gap: '10px' }}>
                        <button
                          className="btn btn-secondary"
                          onClick={() => setExpandedDelivery(
                            expandedDelivery === delivery.id ? null : delivery.id
                          )}
                        >
                          {expandedDelivery === delivery.id ? 'Hide Map' : 'Show Map'}
                        </button>
                        {nextStatus && (
                          <button
                            className="btn btn-success"
                            onClick={() => handleStatusUpdate(delivery.id, nextStatus)}
                          >
                            Mark as {nextStatus.replace('_', ' ')}
                          </button>
                        )}
                      </div>
                      
                      {expandedDelivery === delivery.id && (
                        <div style={{ marginTop: '20px' }}>
                          <DeliveryMap
                            pickupLocation={delivery.pickupLocation}
                            dropLocation={delivery.dropLocation}
                            deliveryId={delivery.id}
                          />
                        </div>
                      )}
                      
                      {delivery.status === 'DELIVERED' && (
                        <div style={{ marginTop: '15px', padding: '10px', background: '#d1fae5', borderRadius: '5px' }}>
                          <strong style={{ color: '#065f46' }}>✓ Delivery Completed!</strong>
                        </div>
                      )}
                    </div>
                  );
                })
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default CommuterDashboard;

