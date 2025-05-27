import React from 'react';

const Loader = () => {
  return (
    <div className="fixed inset-0 bg-gradient-to-br from-slate-50 to-slate-100 flex items-center justify-center z-50">
      <div className="text-center">
        {/* Logo and Brand */}
        <div className="mb-8">
          <div className="w-16 h-16 mx-auto mb-4 bg-gradient-to-r from-blue-500 to-purple-600 rounded-2xl flex items-center justify-center shadow-lg">
            <svg 
              className="w-8 h-8 text-white" 
              fill="none" 
              stroke="currentColor" 
              viewBox="0 0 24 24"
            >
              <path 
                strokeLinecap="round" 
                strokeLinejoin="round" 
                strokeWidth={2} 
                d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2M9 5a2 2 0 002 2h2a2 2 0 002-2M9 5a2 2 0 012-2h2a2 2 0 012 2m-6 9l2 2 4-4" 
              />
            </svg>
          </div>
          <h1 className="text-3xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
            Taskly
          </h1>
        </div>

        {/* Loader Animation */}
        <div className="relative">
          {/* Main spinner */}
          <div className="w-12 h-12 mx-auto mb-6">
            <div className="absolute inset-0 border-4 border-slate-200 rounded-full"></div>
            <div className="absolute inset-0 border-4 border-transparent border-t-blue-500 rounded-full animate-spin"></div>
          </div>

          {/* Pulsing dots */}
          <div className="flex justify-center space-x-2 mb-6">
            <div className="w-2 h-2 bg-blue-500 rounded-full animate-pulse" style={{animationDelay: '0ms'}}></div>
            <div className="w-2 h-2 bg-purple-500 rounded-full animate-pulse" style={{animationDelay: '150ms'}}></div>
            <div className="w-2 h-2 bg-blue-500 rounded-full animate-pulse" style={{animationDelay: '300ms'}}></div>
          </div>
        </div>

        {/* Loader Text */}
        <div className="space-y-2">
          <p className="text-lg font-medium text-slate-700 animate-pulse">
            Setting up your workspace
          </p>
          <p className="text-sm text-slate-500">
            This will only take a moment...
          </p>
        </div>

        {/* Progress Bar */}
        <div className="mt-8 w-64 mx-auto">
          <div className="h-1 bg-slate-200 rounded-full overflow-hidden">
            <div className="h-full bg-gradient-to-r from-blue-500 to-purple-600 rounded-full animate-pulse"></div>
          </div>
        </div>

        {/* Bottom Elements */}
        <div className="mt-12 space-y-4">
          {/* Feature Cards Animation */}
          <div className="flex justify-center space-x-4">
            <div className="w-8 h-6 bg-slate-200 rounded animate-pulse" style={{animationDelay: '0ms'}}></div>
            <div className="w-12 h-6 bg-slate-200 rounded animate-pulse" style={{animationDelay: '200ms'}}></div>
            <div className="w-10 h-6 bg-slate-200 rounded animate-pulse" style={{animationDelay: '400ms'}}></div>
          </div>
          
          {/* Subtle branding */}
          <p className="text-xs text-slate-400">
            Powered by DIGITAL SPEAK GROUP
          </p>
        </div>
      </div>

      {/* Background decoration */}
      <div className="absolute top-10 left-10 w-20 h-20 bg-blue-100 rounded-full opacity-50 animate-pulse"></div>
      <div className="absolute bottom-10 right-10 w-16 h-16 bg-purple-100 rounded-full opacity-50 animate-pulse" style={{animationDelay: '1s'}}></div>
      <div className="absolute top-1/2 left-20 w-12 h-12 bg-slate-100 rounded-full opacity-30 animate-pulse" style={{animationDelay: '1.5s'}}></div>
    </div>
  );
};

export default Loader;