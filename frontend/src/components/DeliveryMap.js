import React, { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { geocodingService } from '../services/geocodingService';
import './DeliveryMap.css';

// Fix for default marker icons in Leaflet
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
});

const DeliveryMap = ({ pickupLocation, dropLocation, deliveryId, showInfo = true, 
  pickupLat, pickupLng, dropLat, dropLng }) => {
  const [pickupCoords, setPickupCoords] = useState(null);
  const [dropCoords, setDropCoords] = useState(null);
  const [distance, setDistance] = useState(null);
  const [eta, setEta] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const geocodeAddresses = async () => {
      setLoading(true);
      setError(null);
      
      // If coordinates are provided directly, use them
      if (pickupLat && pickupLng && dropLat && dropLng) {
        setPickupCoords({ lat: pickupLat, lng: pickupLng });
        setDropCoords({ lat: dropLat, lng: dropLng });
        setLoading(false);
        return;
      }
      
      // Otherwise, geocode addresses
      try {
        if (pickupLocation) {
          const pickup = await geocodingService.geocode(pickupLocation);
          setPickupCoords(pickup);
        }
        if (dropLocation) {
          // Add delay to respect rate limits (1 request per second)
          await new Promise(resolve => setTimeout(resolve, 1000));
          const drop = await geocodingService.geocode(dropLocation);
          setDropCoords(drop);
        }
      } catch (error) {
        console.error('Geocoding error:', error);
        setError('Unable to load map. Addresses may be invalid or geocoding service unavailable.');
      } finally {
        setLoading(false);
      }
    };

    geocodeAddresses();
  }, [pickupLocation, dropLocation, pickupLat, pickupLng, dropLat, dropLng]);

  useEffect(() => {
    if (pickupCoords && dropCoords) {
      const dist = geocodingService.calculateDistance(
        pickupCoords.lat,
        pickupCoords.lng,
        dropCoords.lat,
        dropCoords.lng
      );
      setDistance(dist);
      
      const etaMinutes = geocodingService.calculateETA(dist);
      setEta(etaMinutes);
    }
  }, [pickupCoords, dropCoords]);

  if (loading) {
    return (
      <div className="map-loading">
        <p>Loading map...</p>
        {showInfo && (
          <p className="map-info">
            <strong>Pickup:</strong> {pickupLocation}<br />
            <strong>Drop:</strong> {dropLocation}
          </p>
        )}
      </div>
    );
  }
  
  if (error || !pickupCoords || !dropCoords) {
    return (
      <div className="map-loading">
        <p style={{ color: '#e74c3c' }}>{error || 'Unable to load map'}</p>
        {showInfo && (
          <p className="map-info">
            <strong>Pickup:</strong> {pickupLocation}<br />
            <strong>Drop:</strong> {dropLocation}
          </p>
        )}
      </div>
    );
  }

  // Center map between pickup and drop locations
  const centerLat = (pickupCoords.lat + dropCoords.lat) / 2;
  const centerLng = (pickupCoords.lng + dropCoords.lng) / 2;

  // Create route line
  const route = [
    [pickupCoords.lat, pickupCoords.lng],
    [dropCoords.lat, dropCoords.lng],
  ];

  // Custom icons
  const pickupIcon = new L.Icon({
    iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-green.png',
    shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
    iconSize: [25, 41],
    iconAnchor: [12, 41],
    popupAnchor: [1, -34],
    shadowSize: [41, 41],
  });

  const dropIcon = new L.Icon({
    iconUrl: 'https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-red.png',
    shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
    iconSize: [25, 41],
    iconAnchor: [12, 41],
    popupAnchor: [1, -34],
    shadowSize: [41, 41],
  });

  return (
    <div className="delivery-map-container">
      {showInfo && (
        <div className="map-info-panel">
          <div className="info-item">
            <span className="info-label">Distance</span>
            <span className="info-value">{distance ? `${distance.toFixed(2)} km` : 'Calculating...'}</span>
          </div>
          <div className="info-item">
            <span className="info-label">Estimated Time</span>
            <span className="info-value">{eta ? `${eta} minutes` : 'Calculating...'}</span>
          </div>
        </div>
      )}
      <MapContainer
        center={[centerLat, centerLng]}
        zoom={12}
        style={{ height: '400px', width: '100%' }}
      >
        <TileLayer
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        />
        <Marker position={[pickupCoords.lat, pickupCoords.lng]} icon={pickupIcon}>
          <Popup>
            <strong>Pickup Location</strong><br />
            {pickupLocation}
          </Popup>
        </Marker>
        <Marker position={[dropCoords.lat, dropCoords.lng]} icon={dropIcon}>
          <Popup>
            <strong>Drop Location</strong><br />
            {dropLocation}
          </Popup>
        </Marker>
        <Polyline positions={route} color="blue" weight={3} opacity={0.7} />
      </MapContainer>
    </div>
  );
};

export default DeliveryMap;

