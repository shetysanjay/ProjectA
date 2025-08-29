const initialState = {
  projects: []
};

export default function projectReducer(state = initialState, action) {
  switch (action.type) {
    case 'SET_PROJECTS':
      return { ...state, projects: action.payload };
    default:
      return state;
  }
}
