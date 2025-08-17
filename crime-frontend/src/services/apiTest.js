import axios from 'axios';

const testEndpoints = async () => {
  const endpoints = [
    { name: 'Health Check', url: 'http://localhost:8080/health' },
    { name: 'Top States', url: 'http://localhost:8080/api/crimes/top-states?crimeType=MURDER&year=2012&n=5' },
    { name: 'Crime Rate', url: 'http://localhost:8080/api/crimes/crime-rate?state=MAHARASHTRA&year=2012&crimeType=MURDER' },
    { name: 'Year Over Year', url: 'http://localhost:8080/api/crimes/year-over-year?state=DELHI%20UT&crimeType=RAPE' }
  ];

  console.log('Testing API endpoints...');
  
  for (const endpoint of endpoints) {
    try {
      console.log(`Testing ${endpoint.name}...`);
      const response = await axios.get(endpoint.url);
      console.log(`${endpoint.name} response:`, response.data);
    } catch (error) {
      console.error(`${endpoint.name} failed:`, {
        status: error.response?.status,
        message: error.message,
        data: error.response?.data
      });
    }
  }
};

export default testEndpoints; 