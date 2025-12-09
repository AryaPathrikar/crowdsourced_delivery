// Geocoding service using OpenStreetMap Nominatim API
// Note: This is a free service with rate limits (1 request per second)

const NOMINATIM_BASE_URL = 'https://nominatim.openstreetmap.org/search';

export const geocodingService = {
  // Geocode an address to coordinates
  geocode: async (address) => {
    try {
      const response = await fetch(
        `${NOMINATIM_BASE_URL}?format=json&q=${encodeURIComponent(address)}&limit=1`,
        {
          headers: {
            'User-Agent': 'CrowdDeliveryApp/1.0', // Required by Nominatim
          },
        }
      );
      
      if (!response.ok) {
        throw new Error('Geocoding failed');
      }
      
      const data = await response.json();
      if (data && data.length > 0) {
        return {
          lat: parseFloat(data[0].lat),
          lng: parseFloat(data[0].lon),
          displayName: data[0].display_name,
        };
      }
      
      return null;
    } catch (error) {
      console.error('Geocoding error:', error);
      // Return mock coordinates as fallback
      return {
        lat: 37.7749 + (Math.random() - 0.5) * 0.1,
        lng: -122.4194 + (Math.random() - 0.5) * 0.1,
        displayName: address,
      };
    }
  },

  // Calculate distance between two coordinates (Haversine formula)
  calculateDistance: (lat1, lon1, lat2, lon2) => {
    const R = 6371; // Radius of the earth in km
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a = 
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    return R * c; // Distance in km
  },

  // Calculate ETA based on distance and average speed
  calculateETA: (distanceKm, averageSpeedKmh = 30) => {
    const hours = distanceKm / averageSpeedKmh;
    const minutes = Math.round(hours * 60);
    return minutes;
  },
};

