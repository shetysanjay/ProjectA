import React, { useEffect, useState } from 'react';
import {
  Typography, Table, TableHead, TableRow, TableCell,
  TableBody, Paper, IconButton, MenuItem, Select, Box, Tooltip,
  CircularProgress
} from '@mui/material';
import FilterListIcon from '@mui/icons-material/FilterList';
import DownloadIcon from '@mui/icons-material/Download';
import { useDispatch, useSelector } from 'react-redux';
import { setProjects } from '../redux/actions';
import { CSVLink } from 'react-csv';

const Dashboard = () => {
  const dispatch = useDispatch();
  const projects = useSelector(state => state.projects || []); // safe fallback
  const [ownerFilter, setOwnerFilter] = useState('');
  const [loading, setLoading] = useState(true); // ✅ loading state

  // Compute filtered projects directly
  const filtered = ownerFilter
    ? projects.filter(p => p.owner === ownerFilter)
    : projects;

  useEffect(() => {
    const fetchProjects = async () => {
      setLoading(true); // start loading
      try {
        const res = await fetch('http://localhost:3001/api/projects');
        const data = await res.json();
        dispatch(setProjects(data.projects));
      } catch (error) {
        console.error('Failed to fetch projects:', error);
      }
      setLoading(false); // done loading
    };
    fetchProjects();
  }, [dispatch]);

  const ownerOptions = [...new Set(projects.map(p => p.owner).filter(Boolean))];

  return (
    <Box sx={{ mt: 4 }}>
      <Typography variant="h4" sx={{ color: '#005686', fontWeight: 'bold' }}>
        3DEXPERIENCE DASHBOARD
      </Typography>
      <Typography variant="h6" sx={{ color: '#003c5a', mb: 2 }}>
        ENOVIA | Project Management
      </Typography>

      <Paper sx={{ p: 2 }}>
        <Box sx={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', mb: 2 }}>
          <Box sx={{ display: 'flex', alignItems: 'center' }}>
            <FilterListIcon sx={{ color: '#005686', mr: 1 }} />
            <Select
              value={ownerFilter}
              onChange={(e) => setOwnerFilter(e.target.value)}
              displayEmpty
              size="small"
              sx={{ minWidth: 150 }}
            >
              <MenuItem value="">All Owners</MenuItem>
              {ownerOptions.map(owner => (
                <MenuItem key={owner} value={owner}>{owner}</MenuItem>
              ))}
            </Select>
          </Box>
          {filtered.length > 0 && (
            <Tooltip title="Download to CSV File" arrow>
              <span>
                <CSVLink
                  data={filtered}
                  filename={`projects_${ownerFilter || 'all'}.csv`}
                  style={{ textDecoration: 'none' }}
                >
                  <IconButton color="primary">
                    <DownloadIcon sx={{ color: '#005686' }} />
                  </IconButton>
                </CSVLink>
              </span>
            </Tooltip>
          )}
        </Box>

        {loading ? (
          <Box sx={{ textAlign: 'center', my: 4 }}>
            <CircularProgress sx={{ color: '#005686' }} />
            <Typography variant="body2" sx={{ mt: 1 }}>Loading projects...</Typography>
          </Box>
        ) : (
          <Table>
            <TableHead>
              <TableRow sx={{ backgroundColor: '#368ec4' }}>
                <TableCell sx={{ color: 'white' }}>Owner</TableCell>
                <TableCell sx={{ color: 'white' }}>Title</TableCell>
                <TableCell sx={{ color: 'white' }}>Name</TableCell>
              </TableRow>
            </TableHead>
            <TableBody>
              {filtered.map((p, idx) => (
                <TableRow key={idx}>
                  <TableCell>{p.owner}</TableCell>
                  <TableCell>{p.title}</TableCell>
                  <TableCell>{p.name}</TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        )}
      </Paper>
    </Box>
  );
};

export default Dashboard;
