// src/redux/actions.js
import axios from 'axios';


export const setProjects = (projects) => ({
  type: 'SET_PROJECTS',
  payload: projects
});

export const fetchProjects = () => async (dispatch) => {
  try {
    const response = await axios.get('http://localhost:3001/api/projects');
    dispatch(setProjects(response.data.projects)); // only the array!
  } catch (error) {
    console.error('❌ Failed to fetch projects:', error.message);
  }
};
