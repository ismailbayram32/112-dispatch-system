import { useState } from 'react';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';

function App() {
  const [loggedIn, setLoggedIn] = useState(!!localStorage.getItem('token'));

  const handleLogin = () => setLoggedIn(true);

  const handleLogout = () => {
    localStorage.clear();
    setLoggedIn(false);
  };

  return loggedIn
    ? <Dashboard onLogout={handleLogout} />
    : <Login onLogin={handleLogin} />;
}

export default App;
