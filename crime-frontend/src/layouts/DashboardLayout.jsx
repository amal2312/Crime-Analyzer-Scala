import React from 'react';
import { Box, Container } from '@mui/material';
import Header from '../components/common/Header';
import Footer from '../components/common/Footer';

const DashboardLayout = ({ children }) => {
  return (
    <Box
      sx={{
        display: 'flex',
        flexDirection: 'column',
        minHeight: '100vh',
      }}
    >
      <Header />
      <Container
        component="main"
        maxWidth="lg"
        sx={{
          flex: 1,
          py: 4,
        }}
      >
        {children}
      </Container>
      <Footer />
    </Box>
  );
};

export default DashboardLayout;
