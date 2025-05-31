import React, { useState } from 'react';
import { 
  X, 
  Calendar, 
  Clock, 
  Tag, 
  Users, 
  Plus, 
  Trash2, 
  MessageSquare, 
  Paperclip, 
  Sparkles,
  MoreHorizontal,
  ChevronDown,
  ChevronRight,
  Circle,
  CheckCircle2,
  AlertCircle,
  Star,
  Send
} from 'lucide-react';

interface Task {
  id: string;
  name: string;
  status: 'TO_DO' | 'IN_PROGRESS' | 'COMPLETE' | 'CANCELED';
  priority: 'URGENT' | 'HIGH' | 'NORMAL' | 'LOW';
  assigneeId?: string;
  dueDate?: string;
  description?: string;
  tags?: string[];
  timeSpent?: number;
  subtasks?: Subtask[];
}

interface Subtask {
  id: string;
  name: string;
  completed: boolean;
  assigneeId?: string;
  priority?: string;
  dueDate?: string;
}

const TaskModal = () => {
  const [isOpen, setIsOpen] = useState(true);
  const [activeTab, setActiveTab] = useState('details');
  const [showSubtasks, setShowSubtasks] = useState(true);
  const [newComment, setNewComment] = useState('');
  
  const [task, setTask] = useState<Task>({
    id: '86995pwvd',
    name: 'Terminer la premiere version',
    status: 'IN_PROGRESS',
    priority: 'HIGH',
    assigneeId: 'benfill',
    dueDate: '2024-05-12',
    description: '',
    tags: [],
    timeSpent: 0,
    subtasks: [
      { id: '1', name: 'Auth Integration', completed: false, assigneeId: 'benfill', priority: 'HIGH' },
      { id: '2', name: 'ClickUp clone (Front End)', completed: true, assigneeId: 'benfill' },
      { id: '3', name: 'ClickUp clone (Backend End)', completed: false, priority: 'HIGH' },
      { id: '4', name: 'Custom Fields', completed: false },
      { id: '5', name: 'Dynamic Status', completed: false }
    ]
  });

  const users = [
    { id: 'benfill', name: 'Anas Benfill', avatar: 'B', color: 'bg-blue-500' },
    { id: 'user2', name: 'Jane Smith', avatar: 'JS', color: 'bg-green-500' },
    { id: 'user3', name: 'Alex Johnson', avatar: 'AJ', color: 'bg-purple-500' }
  ];

  const statusOptions = [
    { value: 'TO_DO', label: 'To Do', color: 'bg-gray-500' },
    { value: 'IN_PROGRESS', label: 'Travail Dessus', color: 'bg-blue-500' },
    { value: 'COMPLETE', label: 'Complete', color: 'bg-green-500' },
    { value: 'CANCELED', label: 'Canceled', color: 'bg-red-500' }
  ];

  const priorityOptions = [
    { value: 'URGENT', label: 'Urgent', color: 'text-red-600', icon: '🔴' },
    { value: 'HIGH', label: 'High', color: 'text-orange-600', icon: '🟡' },
    { value: 'NORMAL', label: 'Normal', color: 'text-blue-600', icon: '🟢' },
    { value: 'LOW', label: 'Low', color: 'text-gray-600', icon: '⚪' }
  ];

  const activities = [
    {
      id: '1',
      user: 'Anas Falah',
      action: 'created subtask',
      target: 'Dynamic Status',
      time: 'May 27 at 8:36 am',
      type: 'create'
    }
  ];

  const handleSubtaskToggle = (subtaskId: string) => {
    setTask(prev => ({
      ...prev,
      subtasks: prev.subtasks?.map(st => 
        st.id === subtaskId ? { ...st, completed: !st.completed } : st
      )
    }));
  };

  const addSubtask = () => {
    const newSubtask: Subtask = {
      id: Date.now().toString(),
      name: '',
      completed: false
    };
    setTask(prev => ({
      ...prev,
      subtasks: [...(prev.subtasks || []), newSubtask]
    }));
  };

  const updateSubtask = (subtaskId: string, field: keyof Subtask, value: any) => {
    setTask(prev => ({
      ...prev,
      subtasks: prev.subtasks?.map(st => 
        st.id === subtaskId ? { ...st, [field]: value } : st
      )
    }));
  };

  const deleteSubtask = (subtaskId: string) => {
    setTask(prev => ({
      ...prev,
      subtasks: prev.subtasks?.filter(st => st.id !== subtaskId)
    }));
  };

  const getCurrentStatus = () => {
    return statusOptions.find(s => s.value === task.status) || statusOptions[0];
  };

  const getCurrentPriority = () => {
    return priorityOptions.find(p => p.value === task.priority) || priorityOptions[2];
  };

  const getAssignedUser = () => {
    return users.find(u => u.id === task.assigneeId);
  };

  if (!isOpen) {
    return (
      <div className="flex items-center justify-center min-h-screen bg-gray-100">
        <button
          onClick={() => setIsOpen(true)}
          className="px-6 py-3 bg-blue-600 text-white rounded-lg hover:bg-blue-700 transition-colors"
        >
          Open Task Modal
        </button>
      </div>
    );
  }

  return (
    <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-lg shadow-2xl w-full max-w-6xl h-[90vh] flex flex-col overflow-hidden">
        {/* Header */}
        <div className="flex items-center justify-between p-4 border-b border-gray-200">
          <div className="flex items-center gap-3">
            <div className="flex items-center gap-2 text-sm text-gray-600">
              <span>Task</span>
              <span>#{task.id}</span>
              <div className="flex items-center gap-1">
                <Sparkles className="w-4 h-4 text-purple-500" />
                <span className="text-purple-600 cursor-pointer hover:underline">Ask AI</span>
              </div>
            </div>
          </div>
          <button
            onClick={() => setIsOpen(false)}
            className="p-1 hover:bg-gray-100 rounded-full transition-colors"
          >
            <X className="w-5 h-5 text-gray-600" />
          </button>
        </div>

        <div className="flex flex-1 overflow-hidden">
          {/* Main Content */}
          <div className="flex-1 flex flex-col overflow-hidden">
            <div className="p-6 flex-1 overflow-auto">
              {/* Task Title */}
              <input
                type="text"
                value={task.name}
                onChange={(e) => setTask(prev => ({ ...prev, name: e.target.value }))}
                className="text-2xl font-bold w-full border-none outline-none mb-6 p-0"
                placeholder="Task name"
              />

              {/* AI Suggestions */}
              <div className="mb-6 p-3 bg-purple-50 rounded-lg border border-purple-200">
                <div className="flex items-center gap-2 text-purple-700 text-sm">
                  <Sparkles className="w-4 h-4" />
                  <span>Ask Brain to</span>
                  <button className="text-purple-600 hover:underline">write a description</button>
                  <span>·</span>
                  <button className="text-purple-600 hover:underline">create a summary</button>
                  <span>·</span>
                  <button className="text-purple-600 hover:underline">find similar tasks</button>
                  <span>or</span>
                  <button className="text-purple-600 hover:underline">ask about this task</button>
                </div>
              </div>

              {/* Properties Grid */}
              <div className="grid grid-cols-4 gap-4 mb-6">
                {/* Status */}
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Status</label>
                  <div className="relative">
                    <button className="w-full flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50">
                      <div className={`w-3 h-3 rounded-full ${getCurrentStatus().color}`}></div>
                      <span className="text-sm">{getCurrentStatus().label}</span>
                      <ChevronDown className="w-4 h-4 ml-auto" />
                    </button>
                  </div>
                </div>

                {/* Assignees */}
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Assignees</label>
                  <div className="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50 cursor-pointer">
                    {getAssignedUser() ? (
                      <>
                        <div className={`w-6 h-6 rounded-full ${getAssignedUser()?.color} flex items-center justify-center text-white text-xs font-medium`}>
                          {getAssignedUser()?.avatar}
                        </div>
                        <span className="text-sm">{getAssignedUser()?.name}</span>
                      </>
                    ) : (
                      <span className="text-sm text-gray-500">Assign to...</span>
                    )}
                  </div>
                </div>

                {/* Dates */}
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Dates</label>
                  <div className="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50 cursor-pointer">
                    <Calendar className="w-4 h-4 text-gray-500" />
                    <span className="text-sm">May 12</span>
                    <span className="text-xs bg-red-100 text-red-700 px-2 py-1 rounded">2 days ago</span>
                  </div>
                </div>

                {/* Priority */}
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Priority</label>
                  <div className="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50 cursor-pointer">
                    <span>{getCurrentPriority().icon}</span>
                    <span className={`text-sm ${getCurrentPriority().color}`}>{getCurrentPriority().label}</span>
                  </div>
                </div>
              </div>

              {/* Additional Properties */}
              <div className="grid grid-cols-3 gap-4 mb-6">
                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Track Time</label>
                  <div className="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50 cursor-pointer">
                    <Clock className="w-4 h-4 text-gray-500" />
                    <span className="text-sm text-gray-500">Add time</span>
                  </div>
                </div>

                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Tags</label>
                  <div className="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50 cursor-pointer">
                    <Tag className="w-4 h-4 text-gray-500" />
                    <span className="text-sm text-gray-500">Empty</span>
                  </div>
                </div>

                <div>
                  <label className="text-sm font-medium text-gray-700 mb-1 block">Relationships</label>
                  <div className="flex items-center gap-2 p-2 border rounded-lg hover:bg-gray-50 cursor-pointer">
                    <span className="text-sm text-gray-500">Empty</span>
                  </div>
                </div>
              </div>

              {/* Description */}
              <div className="mb-6">
                <button className="flex items-center gap-2 text-gray-600 hover:text-gray-800 text-sm">
                  <Plus className="w-4 h-4" />
                  Add description
                </button>
              </div>

              <div className="mb-6">
                <button className="flex items-center gap-2 text-purple-600 hover:text-purple-700 text-sm">
                  <Sparkles className="w-4 h-4" />
                  Write with AI
                </button>
              </div>

              {/* Tabs */}
              <div className="border-b border-gray-200 mb-6">
                <div className="flex gap-6">
                  <button
                    onClick={() => setActiveTab('details')}
                    className={`pb-2 px-1 text-sm font-medium border-b-2 ${
                      activeTab === 'details' 
                        ? 'border-blue-500 text-blue-600' 
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                    }`}
                  >
                    Details
                  </button>
                  <button
                    onClick={() => setActiveTab('subtasks')}
                    className={`pb-2 px-1 text-sm font-medium border-b-2 flex items-center gap-1 ${
                      activeTab === 'subtasks' 
                        ? 'border-blue-500 text-blue-600' 
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                    }`}
                  >
                    Subtasks
                    <span className="bg-gray-200 text-gray-700 px-2 py-0.5 rounded text-xs">5</span>
                  </button>
                  <button
                    onClick={() => setActiveTab('actions')}
                    className={`pb-2 px-1 text-sm font-medium border-b-2 ${
                      activeTab === 'actions' 
                        ? 'border-blue-500 text-blue-600' 
                        : 'border-transparent text-gray-500 hover:text-gray-700'
                    }`}
                  >
                    Action Items
                  </button>
                </div>
              </div>

              {/* Tab Content */}
              {activeTab === 'subtasks' && (
                <div className="space-y-3">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <button 
                        onClick={() => setShowSubtasks(!showSubtasks)}
                        className="p-1 hover:bg-gray-100 rounded"
                      >
                        {showSubtasks ? 
                          <ChevronDown className="w-4 h-4" /> : 
                          <ChevronRight className="w-4 h-4" />
                        }
                      </button>
                      <h3 className="font-medium">Subtasks</h3>
                      <span className="text-sm text-gray-500">0/5</span>
                      <span className="text-sm text-gray-500">1 Assigned to me</span>
                    </div>
                  </div>

                  {showSubtasks && (
                    <div className="space-y-2">
                      {/* Subtasks Table Header */}
                      <div className="grid grid-cols-12 gap-2 text-xs text-gray-500 font-medium py-2 px-3 bg-gray-50 rounded">
                        <div className="col-span-5">Name</div>
                        <div className="col-span-2">Assignee</div>
                        <div className="col-span-2">Priority</div>
                        <div className="col-span-2">Due date</div>
                        <div className="col-span-1"></div>
                      </div>

                      {/* Subtasks */}
                      {task.subtasks?.map((subtask) => (
                        <div key={subtask.id} className="grid grid-cols-12 gap-2 items-center py-2 px-3 hover:bg-gray-50 rounded group">
                          <div className="col-span-5 flex items-center gap-2">
                            <button
                              onClick={() => handleSubtaskToggle(subtask.id)}
                              className="flex-shrink-0"
                            >
                              {subtask.completed ? 
                                <CheckCircle2 className="w-4 h-4 text-green-500" /> :
                                <Circle className="w-4 h-4 text-gray-400 hover:text-red-500" />
                              }
                            </button>
                            <input
                              type="text"
                              value={subtask.name}
                              onChange={(e) => updateSubtask(subtask.id, 'name', e.target.value)}
                              className={`flex-1 border-none outline-none text-sm ${
                                subtask.completed ? 'line-through text-gray-500' : ''
                              }`}
                              placeholder="Subtask name"
                            />
                          </div>
                          
                          <div className="col-span-2">
                            {subtask.assigneeId && (
                              <div className="flex items-center gap-1">
                                <div className="w-5 h-5 bg-blue-500 rounded-full flex items-center justify-center text-white text-xs">
                                  B
                                </div>
                              </div>
                            )}
                          </div>
                          
                          <div className="col-span-2">
                            {subtask.priority && (
                              <span className="text-xs text-orange-600">High</span>
                            )}
                          </div>
                          
                          <div className="col-span-2">
                            {subtask.dueDate && (
                              <span className="text-xs text-gray-500">{subtask.dueDate}</span>
                            )}
                          </div>
                          
                          <div className="col-span-1">
                            <button
                              onClick={() => deleteSubtask(subtask.id)}
                              className="opacity-0 group-hover:opacity-100 p-1 hover:bg-red-100 rounded"
                            >
                              <Trash2 className="w-3 h-3 text-red-500" />
                            </button>
                          </div>
                        </div>
                      ))}

                      {/* Add Subtask Button */}
                      <button
                        onClick={addSubtask}
                        className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-800 py-2 px-3"
                      >
                        <Plus className="w-4 h-4" />
                        Add subtask
                      </button>
                    </div>
                  )}
                </div>
              )}
            </div>
          </div>

          {/* Activity Sidebar */}
          <div className="w-80 border-l border-gray-200 flex flex-col">
            <div className="p-4 border-b border-gray-200">
              <div className="flex items-center justify-between">
                <h3 className="font-medium">Activity</h3>
                <div className="flex items-center gap-2">
                  <button className="p-1 hover:bg-gray-100 rounded">
                    <MoreHorizontal className="w-4 h-4" />
                  </button>
                  <span className="bg-blue-500 text-white text-xs px-2 py-1 rounded-full">3</span>
                </div>
              </div>
              <button className="text-sm text-blue-600 hover:underline mt-1">
                Show more
              </button>
            </div>

            <div className="flex-1 p-4 space-y-4">
              {/* Activities */}
              {activities.map((activity) => (
                <div key={activity.id} className="flex gap-3">
                  <div className="w-8 h-8 bg-blue-500 rounded-full flex items-center justify-center text-white text-sm font-medium">
                    A
                  </div>
                  <div className="flex-1">
                    <div className="text-sm">
                      <span className="font-medium">{activity.user}</span>
                      <span className="text-gray-600"> {activity.action} </span>
                      <span className="font-medium">{activity.target}</span>
                    </div>
                    <div className="text-xs text-gray-500 mt-1">{activity.time}</div>
                  </div>
                </div>
              ))}

              {/* Comment Input */}
              <div className="flex gap-3 pt-4 border-t border-gray-200">
                <div className="w-8 h-8 bg-blue-500 rounded-full flex items-center justify-center text-white text-sm font-medium">
                  B
                </div>
                <div className="flex-1">
                  <textarea
                    value={newComment}
                    onChange={(e) => setNewComment(e.target.value)}
                    placeholder="Write a comment..."
                    className="w-full border border-gray-200 rounded-lg p-3 text-sm resize-none focus:outline-none focus:ring-2 focus:ring-blue-500"
                    rows={3}
                  />
                  <div className="flex items-center justify-between mt-2">
                    <div className="flex items-center gap-2">
                      <button className="p-1 hover:bg-gray-100 rounded">
                        <Paperclip className="w-4 h-4 text-gray-500" />
                      </button>
                    </div>
                    <button
                      disabled={!newComment.trim()}
                      className="flex items-center gap-1 bg-blue-600 text-white px-3 py-1.5 rounded text-sm hover:bg-blue-700 disabled:bg-gray-300 disabled:cursor-not-allowed"
                    >
                      <Send className="w-3 h-3" />
                      Send
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default TaskModal;