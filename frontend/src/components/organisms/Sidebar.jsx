import React from 'react';
import { Link } from 'react-router-dom';
import Text from '../atoms/Text';

const Sidebar = () => {
  const menuItems = [
    { label: 'Home', path: '/' },
    { label: 'Components', path: '/components' },
    { label: 'Categories', path: '/categories' },
    { label: 'Settings', path: '/settings' }
  ];

  return (
    <aside className="w-64 bg-gray-100 h-screen p-6 shadow-inner hidden md:block">
      <nav>
        <ul className="space-y-4">
          {menuItems.map((item) => (
            <li key={item.path}>
              <Link
                to={item.path}
                className="block"
              >
                <Text
                  variant="nav"
                  className="text-gray-700 hover:text-purple-600 transition-colors cursor-pointer"
                >
                  {item.label}
                </Text>
              </Link>
            </li>
          ))}
        </ul>
      </nav>
    </aside>
  );
};

export default Sidebar;
