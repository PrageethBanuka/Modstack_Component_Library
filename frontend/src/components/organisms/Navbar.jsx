import React from 'react';
import { Link, useLocation } from 'react-router-dom';
import Button from '../atoms/Button';

/**
 * Navigation bar component
 * Displays the main navigation with logo and links
 */

const Navbar = () => {
  const location = useLocation();
  const isLoggedIn = Boolean(localStorage.getItem('jwt'));

  // Navigation items configuration
  const navItems = [
    { label: 'Components', path: '/components' },
    { label: 'Categories', path: '/categories' },
    { label: 'About', path: '/about' },
  ];
  if (isLoggedIn) {
    navItems.push({ label: 'Library', path: '/library' });
  }

  return (
    <nav className="bg-white border-b border-gray-100">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between h-16">
          {/* Logo and brand */}
          <div className="flex items-center">
            <Link to="/" className="flex items-center">
              <img
                src="/logo.svg"
                alt="ModStack"
                className="h-16 w-auto"
              />
            </Link>
          </div>

          {/* Navigation Links */}
          <div className="hidden md:flex md:items-center md:space-x-6 md:justify-start flex-1 px-16">
            {navItems.map((item) => (
              <Link
                key={item.path}
                to={item.path}
                className={`px-3 py-2 text-sm font-medium ${
                  location.pathname === item.path
                    ? 'text-purple-600'
                    : 'text-gray-500 hover:text-gray-900'
                } transition-colors`}
              >
                {item.label}
              </Link>
            ))}
          </div>

          {/* Action Buttons */}
          <div className="flex items-center gap-4">
            {!isLoggedIn ? (
              <>
                <Link to="/register">
                  <Button
                    variant="primary"
                    size="md"
                  >
                    Get Started
                  </Button>
                </Link>
                <Link to="/login">
                  <Button
                    variant="secondary"
                    size="md"
                  >
                    Sign in
                  </Button>
                </Link>
              </>
            ) : (
              <Button
                variant="secondary"
                size="md"
                onClick={() => {
                  localStorage.removeItem('jwt');
                  window.location.reload();
                }}
              >
                Logout
              </Button>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;
