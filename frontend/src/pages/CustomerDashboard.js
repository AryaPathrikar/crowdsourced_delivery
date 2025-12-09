import React, { useState, useEffect, useCallback } from 'react';
import { customerAPI } from '../services/api';
import DeliveryMap from '../components/DeliveryMap';
import { geocodingService } from '../services/geocodingService';

const CustomerDashboard = () => {
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    pickupLocation: '',
    dropLocation: '',
    price: '',
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [expandedDelivery, setExpandedDelivery] = useState(null);
  const [deliveryDistances, setDeliveryDistances] = useState({});
  const [priceCalculation, setPriceCalculation] = useState(null);
  const [calculatingPrice, setCalculatingPrice] = useState(false);
  const [pickupCoords, setPickupCoords] = useState(null);
  const [dropCoords, setDropCoords] = useState(null);

  useEffect(() => {
    loadDeliveries();
  }, []);

  useEffect(() => {
    // Calculate distances for all deliveries
    const calculateDistances = async () => {
      const distances = {};
      for (const delivery of deliveries) {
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

    if (deliveries.length > 0) {
      calculateDistances();
    }
  }, [deliveries]);

  const loadDeliveries = async () => {
    try {
      const response = await customerAPI.getMyDeliveries();
      setDeliveries(response.data);
    } catch (error) {
      console.error('Error loading deliveries:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
    // Reset price calculation when locations change
    setPriceCalculation(null);
    setPickupCoords(null);
    setDropCoords(null);
  };

  // Calculate price when both locations are geocoded
  const calculatePrice = useCallback(async (pickup, drop) => {
    if (!pickup || !drop) return;
    
    setCalculatingPrice(true);
    try {
      const response = await customerAPI.calculatePrice(
        pickup.lat,
        pickup.lng,
        drop.lat,
        drop.lng
      );
      setPriceCalculation(response.data);
      // Auto-fill the price field
      setFormData(prev => ({
        ...prev,
        price: response.data.calculatedPrice.toFixed(2),
      }));
    } catch (error) {
      console.error('Error calculating price:', error);
      setError('Failed to calculate price. Please enter price manually.');
    } finally {
      setCalculatingPrice(false);
    }
  }, []);

  // Geocode addresses when both are filled
  useEffect(() => {
    let cancelled = false;
    
    const geocodeAndCalculate = async () => {
      if (!formData.pickupLocation || !formData.dropLocation) {
        return;
      }

      // Only geocode if we don't have coordinates yet
      if (pickupCoords && dropCoords) {
        return;
      }

      try {
        // Geocode pickup location
        const pickup = await geocodingService.geocode(formData.pickupLocation);
        if (cancelled) return;
        await new Promise(resolve => setTimeout(resolve, 1000)); // Rate limit
        setPickupCoords(pickup);
        
        // Geocode drop location
        const drop = await geocodingService.geocode(formData.dropLocation);
        if (cancelled) return;
        await new Promise(resolve => setTimeout(resolve, 1000)); // Rate limit
        setDropCoords(drop);
      } catch (error) {
        if (cancelled) return;
        console.error('Error geocoding addresses:', error);
        setError('Could not find coordinates for addresses. Please enter price manually.');
      }
    };

    geocodeAndCalculate();

    return () => {
      cancelled = true;
    };
  }, [formData.pickupLocation, formData.dropLocation]);

  // Calculate price when coordinates are available
  useEffect(() => {
    if (pickupCoords && dropCoords) {
      calculatePrice(pickupCoords, dropCoords);
    }
  }, [pickupCoords, dropCoords, calculatePrice]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    // Validate that we have either coordinates or price
    if (!pickupCoords || !dropCoords) {
      if (!formData.price || parseFloat(formData.price) <= 0) {
        setError('Please wait for price calculation or enter a price manually.');
        return;
      }
    }

    try {
      const deliveryData = {
        pickupLocation: formData.pickupLocation,
        dropLocation: formData.dropLocation,
      };

      // Always include coordinates if available (for automatic pricing)
      if (pickupCoords && dropCoords) {
        deliveryData.pickupLat = pickupCoords.lat;
        deliveryData.pickupLng = pickupCoords.lng;
        deliveryData.dropLat = dropCoords.lat;
        deliveryData.dropLng = dropCoords.lng;
        // Don't send price - backend will calculate it
      } else if (formData.price && parseFloat(formData.price) > 0) {
        // Fallback: send price if coordinates not available
        deliveryData.price = parseFloat(formData.price);
      } else {
        setError('Unable to calculate price. Please ensure addresses are valid or enter price manually.');
        return;
      }

      await customerAPI.createDelivery(deliveryData);
      setSuccess('Delivery created successfully!');
      setFormData({ pickupLocation: '', dropLocation: '', price: '' });
      setPriceCalculation(null);
      setPickupCoords(null);
      setDropCoords(null);
      setShowForm(false);
      loadDeliveries();
    } catch (error) {
      setError(error.response?.data?.error || error.response?.data?.message || 'Failed to create delivery');
    }
  };

  const getStatusBadgeClass = (status) => {
    return `status-badge status-${status.toLowerCase().replace('_', '-')}`;
  };

  if (loading) {
    return <div className="loading">Loading your deliveries...</div>;
  }

  return (
    <div className="container">
      <div style={{ marginTop: '40px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '30px' }}>
          <h1 style={{ color: 'white' }}>Customer Dashboard</h1>
          <button
            className="btn btn-primary"
            onClick={() => setShowForm(!showForm)}
          >
            {showForm ? 'Cancel' : '+ Create Delivery'}
          </button>
        </div>

        {showForm && (
          <div className="card" style={{ marginBottom: '30px' }}>
            <h2>Create New Delivery</h2>
            {error && <div className="error-message">{error}</div>}
            {success && <div className="success-message">{success}</div>}
            
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label>Pickup Location</label>
                <input
                  type="text"
                  name="pickupLocation"
                  value={formData.pickupLocation}
                  onChange={handleChange}
                  required
                  placeholder="e.g., 123 Main St, City A"
                />
              </div>
              
              <div className="form-group">
                <label>Drop Location</label>
                <input
                  type="text"
                  name="dropLocation"
                  value={formData.dropLocation}
                  onChange={handleChange}
                  required
                  placeholder="e.g., 456 Oak Ave, City B"
                />
              </div>
              
              <div className="form-group">
                <label>Price ($) - Auto-calculated</label>
                <input
                  type="number"
                  name="price"
                  value={formData.price}
                  onChange={handleChange}
                  min="0"
                  step="0.01"
                  placeholder="Calculating..."
                  disabled={calculatingPrice || (pickupCoords && dropCoords)}
                  style={{ 
                    backgroundColor: (pickupCoords && dropCoords) ? '#f0f0f0' : 'white',
                    cursor: (pickupCoords && dropCoords) ? 'not-allowed' : 'text'
                  }}
                />
                {calculatingPrice && (
                  <small style={{ color: '#667eea', display: 'block', marginTop: '5px' }}>
                    Calculating price...
                  </small>
                )}
                {priceCalculation && !calculatingPrice && (
                  <div style={{ marginTop: '10px', padding: '10px', background: '#f0f0f0', borderRadius: '5px' }}>
                    <div style={{ fontSize: '14px', marginBottom: '5px' }}>
                      <strong>Price Breakdown:</strong>
                    </div>
                    <div style={{ fontSize: '12px', color: '#666' }}>
                      Base: ${priceCalculation.basePrice.toFixed(2)}<br />
                      Distance ({priceCalculation.distanceKm.toFixed(2)} km): ${priceCalculation.distancePrice.toFixed(2)}<br />
                      {priceCalculation.surgeLevel !== 'NONE' && (
                        <>
                          <span style={{ color: priceCalculation.surgeLevel === 'HIGH' ? '#e74c3c' : '#f39c12' }}>
                            Surge ({priceCalculation.surgeLevel}): {((priceCalculation.surgeMultiplier - 1) * 100).toFixed(0)}%
                          </span><br />
                        </>
                      )}
                      <strong style={{ fontSize: '14px', color: '#667eea' }}>
                        Total: ${priceCalculation.calculatedPrice.toFixed(2)}
                      </strong>
                      {priceCalculation.openDeliveriesCount > 0 && (
                        <div style={{ marginTop: '5px', fontSize: '11px', color: '#999' }}>
                          {priceCalculation.openDeliveriesCount} open deliveries (affecting surge pricing)
                        </div>
                      )}
                    </div>
                  </div>
                )}
              </div>
              
              <button type="submit" className="btn btn-primary" disabled={calculatingPrice}>
                {calculatingPrice ? 'Calculating...' : 'Create Delivery'}
              </button>
            </form>
          </div>
        )}

        <div className="card">
          <h2>My Deliveries</h2>
          
          {deliveries.length === 0 ? (
            <div className="empty-state">
              <h3>No deliveries yet</h3>
              <p>Create your first delivery request to get started!</p>
            </div>
          ) : (
            deliveries.map((delivery) => (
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
                  {delivery.commuterName && (
                    <div className="info-item">
                      <span className="info-label">Commuter</span>
                      <span className="info-value">{delivery.commuterName}</span>
                    </div>
                  )}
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
                  {delivery.status === 'OPEN' && (
                    <button
                      className="btn btn-danger"
                      onClick={async () => {
                        try {
                          await customerAPI.updateDeliveryStatus(delivery.id, 'CANCELLED');
                          loadDeliveries();
                        } catch (error) {
                          alert(error.response?.data?.error || 'Failed to cancel delivery');
                        }
                      }}
                    >
                      Cancel Delivery
                    </button>
                  )}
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
      </div>
    </div>
  );
};

export default CustomerDashboard;

