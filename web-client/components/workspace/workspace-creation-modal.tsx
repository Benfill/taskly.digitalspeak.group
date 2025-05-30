"use client";

import React, { useState } from 'react';
import { ChevronLeft, X, Users, Building, GraduationCap, Check } from 'lucide-react';
import { useWorkspace } from '@/lib/workspaceContext';

const WorkspaceModal = () => {
  const [currentStep, setCurrentStep] = useState(1);
  const [selectedType, setSelectedType] = useState('');
  const [workspaceName, setWorkspaceName] = useState('');
  const [teamSize, setTeamSize] = useState('');
  const [primaryUse, setPrimaryUse] = useState('');
  // Destructure isOpen and toggleWorkspaceModal from useWorkspace
  const { isWorkspaceModalOpen: isOpen, toggleWorkspaceModal, createWorkspace } = useWorkspace();

  const workspaceTypes = [
    {
      id: 'work',
      label: 'Work',
      icon: Building,
      description: 'For professional teams and projects'
    },
    {
      id: 'personal',
      label: 'Personal',
      icon: Users,
      description: 'For personal tasks and organization'
    },
    {
      id: 'school',
      label: 'School',
      icon: GraduationCap,
      description: 'For educational projects and studies'
    }
  ];

  const teamSizes = [
    'Just me',
    '2-5 people',
    '6-15 people',
    '16-50 people',
    '50+ people'
  ];

  const primaryUses = [
    'Project Management',
    'Task Tracking',
    'Team Collaboration',
    'Document Management',
    'Client Work',
    'Personal Organization'
  ];

  const handleNext = () => {
    if (currentStep < 4) {
      setCurrentStep(currentStep + 1);
    }
  };

  const handleBack = () => {
    if (currentStep > 1) {
      setCurrentStep(currentStep - 1);
    }
  };

  const handleTypeSelect = (type: string) => { // Explicitly type 'type' as string
    setSelectedType(type);
    setTimeout(() => handleNext(), 300);
  };

  const handleComplete = async () => {
    // Close the modal
    toggleWorkspaceModal();

    // Log the collected data (for debugging/info)
    console.log('Attempting to create workspace with:', {
      type: selectedType,
      name: workspaceName,
      teamSize,
      primaryUse
    });

    try {
      const newWorkspace = await createWorkspace({
        description: selectedType, // Using selectedType as description
        name: workspaceName,
      });
      console.log('Workspace created successfully:', newWorkspace);
      // You might want to reset the form or navigate here after successful creation
      setCurrentStep(1); // Reset to first step for next time modal opens
      setSelectedType('');
      setWorkspaceName('');
      setTeamSize('');
      setPrimaryUse('');

    } catch (error) {
      console.error("Failed to create workspace:", error);
      // You might want to show an error message to the user in the UI
    }
  };

  // If the modal is not open, don't render anything
  if (!isOpen) {
    return null;
  }

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-md relative overflow-hidden">
        {/* Header */}
        <div className="flex items-center justify-between p-6 border-b border-gray-200">
          <div className="flex items-center gap-3">
            {currentStep > 1 && (
              <button
                onClick={handleBack}
                className="p-1 hover:bg-gray-100 rounded-full transition-colors"
              >
                <ChevronLeft className="w-5 h-5 text-gray-600" />
              </button>
            )}
            <div className="flex items-center gap-2">
              <div className="w-8 h-8 bg-gradient-to-r from-pink-500 to-purple-600 rounded-lg flex items-center justify-center">
                <div className="w-4 h-4 bg-white rounded-sm"></div>
              </div>
              <span className="font-semibold text-gray-900">ClickUp</span>
            </div>
          </div>
          <button
            onClick={toggleWorkspaceModal} // Correctly call the toggle function
            className="p-1 hover:bg-gray-100 rounded-full transition-colors"
          >
            <X className="w-5 h-5 text-gray-600" />
          </button>
        </div>

        {/* Progress Bar */}
        <div className="px-6 py-4">
          <div className="flex items-center gap-2">
            {[1, 2, 3, 4].map((step) => (
              <div
                key={step}
                className={`h-2 flex-1 rounded-full transition-colors ${
                  step <= currentStep ? 'bg-blue-600' : 'bg-gray-200'
                }`}
              />
            ))}
          </div>
        </div>

        {/* Content */}
        <div className="px-6 pb-6">
          {/* Step 1: Workspace Type */}
          {currentStep === 1 && (
            <div className="text-center">
              <h2 className="text-2xl font-bold text-gray-900 mb-2">
                Welcome, Benfill!
              </h2>
              <h3 className="text-xl font-semibold text-gray-700 mb-8">
                What will you use this Workspace for?
              </h3>
              <div className="space-y-3">
                {workspaceTypes.map((type) => {
                  const IconComponent = type.icon;
                  return (
                    <button
                      key={type.id}
                      onClick={() => handleTypeSelect(type.id)}
                      className={`w-full p-4 rounded-lg border-2 transition-all hover:border-blue-300 hover:bg-blue-50 ${
                        selectedType === type.id
                          ? 'border-blue-600 bg-blue-50'
                          : 'border-gray-200'
                      }`}
                    >
                      <div className="flex items-center gap-3">
                        <IconComponent className="w-6 h-6 text-gray-600" />
                        <div className="text-left">
                          <div className="font-semibold text-gray-900">
                            {type.label}
                          </div>
                          <div className="text-sm text-gray-600">
                            {type.description}
                          </div>
                        </div>
                      </div>
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {/* Step 2: Workspace Name */}
          {currentStep === 2 && (
            <div className="text-center">
              <h3 className="text-xl font-semibold text-gray-900 mb-8">
                What's the name of your workspace?
              </h3>
              <input
                type="text"
                value={workspaceName}
                onChange={(e) => setWorkspaceName(e.target.value)}
                placeholder="Enter workspace name"
                className="w-full p-4 border-2 border-gray-200 rounded-lg focus:border-blue-600 focus:outline-none text-center text-lg"
                autoFocus
              />
              <button
                onClick={handleNext}
                disabled={!workspaceName.trim()}
                className="w-full mt-6 py-3 bg-blue-600 text-white rounded-lg font-semibold hover:bg-blue-700 transition-colors disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                Continue
              </button>
            </div>
          )}

          {/* Step 3: Team Size */}
          {currentStep === 3 && (
            <div className="text-center">
              <h3 className="text-xl font-semibold text-gray-900 mb-8">
                How big is your team?
              </h3>
              <div className="space-y-3">
                {teamSizes.map((size) => (
                  <button
                    key={size}
                    onClick={() => {
                      setTeamSize(size);
                      setTimeout(() => handleNext(), 300);
                    }}
                    className={`w-full p-4 rounded-lg border-2 transition-all hover:border-blue-300 hover:bg-blue-50 ${
                      teamSize === size
                        ? 'border-blue-600 bg-blue-50'
                        : 'border-gray-200'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-medium text-gray-900">{size}</span>
                      {teamSize === size && (
                        <Check className="w-5 h-5 text-blue-600" />
                      )}
                    </div>
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Step 4: Primary Use */}
          {currentStep === 4 && (
            <div className="text-center">
              <h3 className="text-xl font-semibold text-gray-900 mb-8">
                What will you primarily use ClickUp for?
              </h3>
              <div className="space-y-3 mb-6">
                {primaryUses.map((use) => (
                  <button
                    key={use}
                    onClick={() => setPrimaryUse(use)}
                    className={`w-full p-4 rounded-lg border-2 transition-all hover:border-blue-300 hover:bg-blue-50 ${
                      primaryUse === use
                        ? 'border-blue-600 bg-blue-50'
                        : 'border-gray-200'
                    }`}
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-medium text-gray-900">{use}</span>
                      {primaryUse === use && (
                        <Check className="w-5 h-5 text-blue-600" />
                      )}
                    </div>
                  </button>
                ))}
              </div>
              <button
                onClick={handleComplete}
                disabled={!primaryUse}
                className="w-full py-3 bg-blue-600 text-white rounded-lg font-semibold hover:bg-blue-700 transition-colors disabled:bg-gray-300 disabled:cursor-not-allowed"
              >
                Complete Setup
              </button>
            </div>
          )}
        </div>

        {/* Info Banner */}
        {currentStep === 1 && (
          <div className="bg-blue-50 border-t border-blue-100 px-6 py-3">
            <div className="flex items-center gap-2 text-sm text-blue-700">
              <div className="w-4 h-4 rounded-full bg-blue-200 flex items-center justify-center">
                <span className="text-xs font-bold text-blue-700">i</span>
              </div>
              <span>Creating a new Workspace? Keep in mind info can't be transferred across Workspaces.</span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default WorkspaceModal;
