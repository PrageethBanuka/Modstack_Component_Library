import React from 'react';
import PropTypes from 'prop-types';
import Text from '../atoms/Text';
import IconButton from '../atoms/IconButton';

/**
 * Card Header molecule combining title and actions
 */
const CardHeader = ({ 
  title,
  actions,
  className = '',
  ...props 
}) => {
  return (
    <div 
      className={`flex justify-between items-center mb-4 ${className}`}
      {...props}
    >
      <Text variant="h4" className="truncate">
        {title}
      </Text>
      {actions && (
        <div className="flex gap-2">
          {actions}
        </div>
      )}
    </div>
  );
};

CardHeader.propTypes = {
  title: PropTypes.string.isRequired,
  actions: PropTypes.node,
  className: PropTypes.string
};

export default CardHeader;
