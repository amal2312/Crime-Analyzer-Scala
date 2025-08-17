import React from 'react';
import { Box, Paper, Typography } from '@mui/material';

const Card = ({ title, children, elevation = 2, sx = {} }) => {
  return (
    <Paper
      elevation={elevation}
      sx={{
        p: 3,
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
        ...sx
      }}
    >
      {title && (
        <Typography variant="h6" component="h2" gutterBottom>
          {title}
        </Typography>
      )}
      <Box sx={{ flex: 1 }}>
        {children}
      </Box>
    </Paper>
  );
};

export default Card;
