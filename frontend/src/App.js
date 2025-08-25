import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import ComponentManager from './pages/componentManager';
import ComponentEditor from './pages/ComponentEditor';
import ComponentViewer from './pages/ComponentViewer';
import Navbar from './components/organisms/Navbar';
import About from './pages/About';
import LoginPage from './pages/Login';
import RegisterPage from './pages/Register';
import ProtectedRoute from './components/ProtectedRoute';
import Library from './pages/Library';
import Categories from './pages/Categories';
import { ToastProvider } from './components/atoms/Toast';

function storeToken(token) {
  localStorage.setItem('jwt', token);
}

const App = () => {
  return (
    <Router>
      <ToastProvider>
        <Navbar />
        {/* Main application container */}
        <div className="min-h-screen bg-white">
          <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/components" element={<ComponentManager />} />
          <Route path="/components/edit/:id" element={<ProtectedRoute><ComponentEditor /></ProtectedRoute>} />
          <Route path="/components/view/:id" element={<ProtectedRoute><ComponentViewer /></ProtectedRoute>} />
          <Route path="/components/create" element={<ProtectedRoute><ComponentEditor /></ProtectedRoute>} />
          <Route path="/library" element={<ProtectedRoute><Library /></ProtectedRoute>} />
          <Route path="/categories" element={<Categories />} />
          <Route path="/about" element={<About />} />
          <Route path="/login" element={<LoginPage onLogin={storeToken} />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/signin" element={<div>Sign In Page (Coming Soon)</div>} />
          <Route path="/dashboard" element={<div>Dashboard (Coming Soon)</div>} />
          </Routes>
        </div>
      </ToastProvider>
    </Router>
  );
};

export default App;