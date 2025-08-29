// src/redux/reducers/projectReducer.js

const initialState = [];

export default function projectReducer(state = initialState, action) {
  switch (action.type) {
    case 'SET_PROJECTS':
      return action.payload; // <-- direct array
    default:
      return state;
  }
}
