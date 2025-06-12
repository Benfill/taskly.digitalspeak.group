'use client';

import React, { useState, useCallback } from 'react';

interface SpaceFormData {
  name: string;
  description: string;
  icon: string;
  isPrivate: boolean;
}

interface CreateSpaceFormProps {
  onClose?: () => void;
  onSubmit?: (data: SpaceFormData) => void;
  onUseTemplates?: () => void;
}

const CreateSpaceForm: React.FC<CreateSpaceFormProps> = ({
  onClose,
  onSubmit,
  onUseTemplates
}) => {
  const [formData, setFormData] = useState<SpaceFormData>({
    name: '',
    description: '',
    icon: 'M',
    isPrivate: true
  });

  const icons = ['M', '🏢', '👥', '💼', '🚀', '⚡', '🎯', '💡', '🔧', '📊'];

  const handleIconClick = useCallback(() => {
    const randomIcon = icons[Math.floor(Math.random() * icons.length)];
    setFormData(prev => ({ ...prev, icon: randomIcon }));
  }, [icons]);

  const handleNameChange = useCallback((e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData(prev => ({ ...prev, name: e.target.value }));
  }, []);

  const handleDescriptionChange = useCallback((e: React.ChangeEvent<HTMLTextAreaElement>) => {
    setFormData(prev => ({ ...prev, description: e.target.value }));
  }, []);

  const handlePrivacyToggle = useCallback(() => {
    setFormData(prev => ({ ...prev, isPrivate: !prev.isPrivate }));
  }, []);

  const handleSubmit = useCallback(() => {
    if (formData.name.trim()) {
      onSubmit?.(formData);
    }
  }, [formData, onSubmit]);

  const isFormValid = formData.name.trim().length > 0;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4">
      {/* Backdrop */}
      <div 
        className="fixed inset-0 bg-black bg-opacity-50 backdrop-blur-sm"
        onClick={onClose}
      />
      
      {/* Modal */}
      <div className="relative max-w-2xl w-full bg-white rounded-xl shadow-xl overflow-hidden animate-in fade-in-0 zoom-in-95 duration-200">
      {/* Header */}
      <div className="px-6 py-6 pb-4 border-b border-gray-200 relative">
        <button 
          className="absolute top-6 right-6 w-6 h-6 flex items-center justify-center text-gray-400 hover:text-gray-600 text-2xl"
          onClick={onClose}
          type="button"
          aria-label="Close form"
        >
          ×
        </button>
        <h2 className="text-xl font-semibold text-gray-900 mb-2">Create a Space</h2>
        <p className="text-sm text-gray-500 leading-relaxed">
          A Space represents teams, departments, or groups, each with its own Lists, workflows, and settings.
        </p>
      </div>

      {/* Form Body */}
      <div className="px-6 py-6">
        {/* Icon & Name */}
        <div className="mb-6">
          <label className="block text-sm font-medium text-gray-700 mb-2" htmlFor="spaceName">
            Icon & name
          </label>
          <div className="flex gap-3 items-start">
            <button
              type="button"
              className="w-12 h-12 border-2 border-gray-200 rounded-lg flex items-center justify-center text-lg font-semibold text-gray-500 bg-gray-50 hover:border-blue-500 hover:bg-blue-50 transition-all duration-200"
              onClick={handleIconClick}
              aria-label="Select icon"
            >
              {formData.icon}
            </button>
            <input
              type="text"
              id="spaceName"
              className="flex-1 px-4 py-3 border-2 border-gray-200 rounded-lg text-sm focus:border-blue-500 focus:ring-2 focus:ring-blue-100 outline-none transition-all duration-200 placeholder-gray-400"
              placeholder="e.g. Marketing, Engineering, HR"
              value={formData.name}
              onChange={handleNameChange}
            />
          </div>
        </div>

        {/* Description */}
        <div className="mb-6">
          <label className="block text-sm font-medium text-gray-700 mb-2" htmlFor="spaceDescription">
            Description <span className="text-xs text-gray-500 font-normal">(optional)</span>
          </label>
          <textarea
            id="spaceDescription"
            className="w-full px-4 py-3 border-2 border-gray-200 rounded-lg text-sm min-h-20 resize-y focus:border-blue-500 focus:ring-2 focus:ring-blue-100 outline-none transition-all duration-200 placeholder-gray-400"
            placeholder="Enter a description for this space..."
            value={formData.description}
            onChange={handleDescriptionChange}
          />
        </div>

        {/* Privacy Setting */}
        <div className="mb-6">
          <div className="flex justify-between items-center py-4">
            <div className="flex-1">
              <div className="text-sm font-medium text-gray-700 mb-1">Make Private</div>
              <div className="text-xs text-gray-500">
                Only you and invited members have access
              </div>
            </div>
            <button
              type="button"
              className={`relative w-12 h-6 rounded-full transition-colors duration-300 ${
                formData.isPrivate ? 'bg-blue-500' : 'bg-gray-300'
              }`}
              onClick={handlePrivacyToggle}
              aria-label={`Privacy setting: ${formData.isPrivate ? 'Private' : 'Public'}`}
            >
              <div
                className={`absolute top-0.5 left-0.5 w-5 h-5 bg-white rounded-full shadow-sm transition-transform duration-300 ${
                  formData.isPrivate ? 'translate-x-0' : 'translate-x-5'
                }`}
              />
            </button>
          </div>
        </div>
      </div>

      {/* Footer */}
      <div className="px-6 py-4 pb-6 flex justify-between items-center">
        <button
          type="button"
          className="text-sm text-gray-500 hover:text-gray-700 underline py-2"
          onClick={onUseTemplates}
        >
          Use Templates
        </button>
        <button
          type="button"
          className="bg-gray-900 text-white px-6 py-3 rounded-lg text-sm font-medium hover:bg-gray-700 disabled:bg-gray-300 disabled:text-gray-500 disabled:cursor-not-allowed transition-colors duration-200"
          onClick={handleSubmit}
          disabled={!isFormValid}
        >
          Continue
        </button>
      </div>
      </div>
    </div>
  );
};

export default CreateSpaceForm;
