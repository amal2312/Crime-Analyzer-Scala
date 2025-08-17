import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Health check
export const checkHealth = async () => {
  try {
    const response = await axios.get('http://localhost:8080/health');
    return response.data;
  } catch (error) {
    console.error('Health check failed:', error);
    throw error;
  }
};

// Dashboard stats
export const fetchDashboardStats = async (crimeType = 'MURDER', state = 'MAHARASHTRA', year = 2012) => {
  try {
    const [topStates, crimeRate, yearlyGrowth] = await Promise.all([
      api.get('/crimes/top-states', {
        params: {
          crimeType,
          year,
          n: 5
        }
      }),
      api.get('/crimes/crime-rate', {
        params: {
          state,
          year,
          crimeType
        }
      }),
      api.get('/crimes/year-over-year', {
        params: {
          state,
          crimeType
        }
      })
    ]);

    return {
      topStates: topStates.data,
      crimeRate: crimeRate.data,
      yearlyGrowth: yearlyGrowth.data
    };
  } catch (error) {
    console.error('Error fetching dashboard stats:', error);
    throw error;
  }
};

// Crime trends (year range)
export const fetchCrimeTrends = async (startYear = 2001, endYear = 2012) => {
  try {
    const response = await api.get('/crimes/by-year-range', {
      params: { startYear, endYear }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching crime trends:', error);
    throw error;
  }
};

// Top crime types for a state
export const fetchTopCrimeTypes = async (state = 'MAHARASHTRA', year = 2012) => {
  try {
    const response = await api.get('/crimes/by-state', {
      params: {
        state,
        year,
        page: 1,
        pageSize: 5
      }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching top crime types:', error);
    throw error;
  }
};

// Compare states
export const compareStates = async (states, crimeTypes, year) => {
  try {
    const response = await api.post('/crimes/compare-states', {
      states,
      crimeTypes,
      year
    });
    return response.data;
  } catch (error) {
    console.error('Error comparing states:', error);
    throw error;
  }
};

// Fetch historical crime rate data
export const fetchCrimeRateHistory = async (state, crimeType) => {
  try {
    // Get crime rates for each year from 2001 to 2012
    const years = Array.from({ length: 12 }, (_, i) => 2001 + i);
    const ratePromises = years.map(year => 
      api.get('/crimes/crime-rate', {
        params: {
          state,
          year,
          crimeType
        }
      })
    );

    const responses = await Promise.all(ratePromises);
    
    // Transform the data into the format expected by the chart
    return responses.map((response, index) => ({
      year: years[index],
      rate: response.data
    }));
  } catch (error) {
    console.error('Error fetching crime rate history:', error);
    throw error;
  }
};

// Add crime record
export const addCrimeRecord = async (record) => {
  try {
    const response = await api.post('/records/add', record);
    return response.data;
  } catch (error) {
    console.error('Error adding crime record:', error);
    throw error;
  }
};

// Update crime record
export const updateCrimeRecord = async (record) => {
  try {
    const response = await api.put('/records/update', record);
    return response.data;
  } catch (error) {
    console.error('Error updating crime record:', error);
    throw error;
  }
};

// Delete crime record
export const deleteCrimeRecord = async (state, year) => {
  try {
    const response = await api.delete('/records/delete', {
      params: { state, year }
    });
    return response.data;
  } catch (error) {
    console.error('Error deleting crime record:', error);
    throw error;
  }
};

// Get crime record by state and year
export const getCrimeRecord = async (state, year) => {
  try {
    const response = await api.get('/crimes/by-state', {
      params: { state, year }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching crime record:', error);
    throw error;
  }
};

// Get single crime record by state and year (for Update tab)
export const fetchSingleCrimeRecord = async (state, year) => {
  try {
    const response = await api.get('/records/get', {
      params: { state, year }
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching single crime record:', error);
    throw error;
  }
};


export default api;
