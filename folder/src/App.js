// import React from 'react';
// import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
// import Dashboard from './components/Dashboard';

// const App = () => (
//   <Router>
//     <Routes>
//       <Route path="/" element={<Dashboard />} />
//     </Routes>
//   </Router>
// );

// export default App;
import React from 'react';
import Dashboard from './components/Dashboard';
import { CssBaseline, Container } from '@mui/material';

function App() {
  return (
    <>
      <CssBaseline />
      <Container maxWidth="lg">
        <Dashboard />
      </Container>
    </>
  );
}

export default App;
