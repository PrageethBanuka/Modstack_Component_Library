import React, { useEffect, useRef, useState, useCallback } from "react";

const ComponentPreview = ({ htmlCode, cssCode, jsCode }) => {
  const iframeRef = useRef(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState(null);

  const setupIframe = useCallback(() => {
    const iframe = iframeRef.current;
    if (!iframe) return;

    try {
      // Reset state
      setError(null);
      setIsLoading(true);

      const fullHTML = `
        <!DOCTYPE html>
        <html lang="en">
          <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <style>
              /* CSS Reset */
              *, *::before, *::after {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
              }
              
              /* Preview container */
              body {
                width: 100%;
                min-height: 100vh;
                display: flex;
                justify-content: center;
                align-items: center;
                background: transparent;
                font-family: system-ui, -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                -webkit-font-smoothing: antialiased;
              }

              /* Component wrapper */
              #component-root {
                position: relative;
                display: flex;
                justify-content: center;
                align-items: center;
                width: 100%;
                min-height: 100%;
                padding: 1rem;
                overflow: auto;
              }

              /* Default text styles */
              body {
                color: #111827;
                line-height: 1.5;
                font-size: 16px;
              }

              /* Button reset */
              button {
                background: none;
                border: none;
                padding: 0;
                cursor: pointer;
                font: inherit;
                color: inherit;
              }

              /* Form element reset */
              input, select, textarea {
                font: inherit;
                color: inherit;
              }

              /* Responsive images */
              img {
                max-width: 100%;
                height: auto;
                display: block;
              }

              /* Dark mode support */
              @media (prefers-color-scheme: dark) {
                body {
                  color: #f3f4f6;
                }
              }

              /* Custom styles */
              ${cssCode || ''}
            </style>
          </head>
          <body>
            <div id="component-root">
              ${htmlCode || ''}
            </div>
            <script>
              // Utility functions
              function debounce(fn, delay = 100) {
                let timeoutId;
                return (...args) => {
                  clearTimeout(timeoutId);
                  timeoutId = setTimeout(() => fn.apply(null, args), delay);
                };
              }

              // Event management
              const eventManager = {
                sendEvent(type, data = {}) {
                  window.parent.postMessage({ type, data }, '*');
                },

                handlers: {
                  click: debounce((e) => {
                    const target = e.target;
                    eventManager.sendEvent('click', {
                      x: e.clientX,
                      y: e.clientY,
                      target: {
                        tag: target.tagName.toLowerCase(),
                        id: target.id,
                        classes: Array.from(target.classList),
                        text: target.textContent?.trim()
                      }
                    });
                  }),

                  mouseover: debounce((e) => {
                    const target = e.target;
                    eventManager.sendEvent('hover', {
                      target: {
                        tag: target.tagName.toLowerCase(),
                        id: target.id,
                        classes: Array.from(target.classList)
                      }
                    });
                  }, 50),

                  input: debounce((e) => {
                    const target = e.target;
                    eventManager.sendEvent('input', {
                      value: target.value,
                      type: target.type,
                      name: target.name
                    });
                  }),

                  submit: (e) => {
                    e.preventDefault();
                    const formData = new FormData(e.target);
                    const data = {};
                    for (let [key, value] of formData.entries()) {
                      data[key] = value;
                    }
                    eventManager.sendEvent('submit', { data });
                  }
                },

                init() {
                  Object.entries(this.handlers).forEach(([event, handler]) => {
                    document.addEventListener(event, handler);
                  });
                }
              };

              // Initialize event listeners
              eventManager.init();

              // Execute component JavaScript in a controlled context
              try {
                const executeCode = new Function('component', \`
                  try {
                    ${jsCode || ''}
                    return true;
                  } catch (error) {
                    throw error;
                  }
                \`);

                const component = {
                  root: document.getElementById('component-root'),
                  sendEvent: eventManager.sendEvent
                };

                if (executeCode(component)) {
                  eventManager.sendEvent('ready');
                }
              } catch (error) {
                console.error('Component error:', error);
                eventManager.sendEvent('error', { 
                  message: error.message,
                  stack: error.stack
                });
              }
            </script>
          </body>
        </html>
      `;
      
      // Create iframe content using Blob for better performance
      const blob = new Blob([fullHTML], { 
        type: 'text/html; charset=utf-8' 
      });
      const url = URL.createObjectURL(blob);
      
      // Handle iframe load and errors
      const handleLoad = () => {
        setIsLoading(false);
        URL.revokeObjectURL(url);
      };

      const handleError = () => {
        setError('Failed to load component preview');
        setIsLoading(false);
        URL.revokeObjectURL(url);
      };

      iframe.onload = handleLoad;
      iframe.onerror = handleError;
      
      // Set iframe source
      iframe.src = url;

      // Listen for messages from iframe
      const handleMessage = (event) => {
        if (event.source !== iframe.contentWindow) return;
        
        const { type, data } = event.data;
        switch (type) {
          case 'error':
            setError(data.message);
            setIsLoading(false);
            break;
          case 'ready':
            setIsLoading(false);
            break;
          default:
            break;
        }
      };

      window.addEventListener('message', handleMessage);
      return () => {
        window.removeEventListener('message', handleMessage);
        URL.revokeObjectURL(url);
      };
    } catch (err) {
      console.error('Preview error:', err);
      setError(err.message);
      setIsLoading(false);
    }
  }, [htmlCode, cssCode, jsCode]);

  // Setup iframe when content changes
  useEffect(() => {
    const cleanup = setupIframe();
    return () => cleanup?.();
  }, [setupIframe]);

  return (
    <div className="relative w-full h-64 rounded-xl overflow-hidden bg-gradient-to-br from-gray-50 to-white dark:from-gray-900 dark:to-gray-800">
      {/* Loading spinner */}
      {isLoading && (
        <div className="absolute inset-0 flex items-center justify-center backdrop-blur-sm">
          <div className="flex flex-col items-center gap-2">
            <div className="w-8 h-8 border-2 border-purple-500 border-t-transparent rounded-full animate-spin" />
            <div className="text-sm text-gray-500 dark:text-gray-400">Loading preview...</div>
          </div>
        </div>
      )}

      {/* Error message */}
      {error && (
        <div className="absolute inset-0 flex items-center justify-center bg-red-50/90 dark:bg-red-900/20 backdrop-blur-sm p-4">
          <div className="max-w-md p-4 text-sm text-center text-red-600 dark:text-red-400 bg-white/90 dark:bg-black/90 rounded-lg shadow-lg">
            <svg className="w-6 h-6 mx-auto mb-2 text-red-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
            <div className="font-medium mb-1">Error</div>
            <div>{error}</div>
          </div>
        </div>
      )}

      {/* Component iframe */}
      <iframe
        ref={iframeRef}
        title="Component Preview"
        className={`w-full h-full border-0 bg-transparent ${
          isLoading || error ? 'opacity-0' : 'opacity-100'
        } transition-all duration-300 ease-in-out`}
        sandbox="allow-scripts allow-forms allow-popups"
      />
    </div>
  );
};

export default ComponentPreview;
