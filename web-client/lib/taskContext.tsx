"use client";

import { createContext, useContext, useState, useEffect, type ReactNode } from "react";
import { api } from "./api";
import { TaskList } from "@/types/TaskList";
import { Task } from "@/types/Task";
import { Folder } from "@/types/Folder"; // Assuming Folder interface is relevant for task lists

// Define the shape of the Task and TaskList context
interface TaskContextType {
  // TaskList states
  currentTaskList: TaskList | null;
  taskLists: TaskList[];
  isTaskListLoading: boolean;
  isTaskListModalOpen: boolean;
  taskListError: string | null;

  // Task states
  currentTask: Task | null;
  tasks: Task[];
  isTaskLoading: boolean;
  isTaskModalOpen: boolean;
  taskError: string | null;

  // TaskList management functions
  setCurrentTaskList: (taskList: TaskList | null) => void;
  changeTaskList: (taskListId: string) => Promise<void>;
  refreshTaskLists: (spaceId: string) => Promise<void>;
  refreshCurrentTaskList: () => Promise<void>;
  toggleTaskListModal: () => void;

  // TaskList CRUD operations
  createTaskList: (data: Partial<TaskList>, spaceId: string) => Promise<TaskList>;
  getTaskList: (spaceID: string) => Promise<TaskList>;
  updateTaskList: (id: string, data: Partial<TaskList>) => Promise<TaskList>;
  deleteTaskList: (id: string) => Promise<void>;

  // Task management functions
  setCurrentTask: (task: Task | null) => void;
  refreshTasks: (taskListId: string) => Promise<void>;
  refreshCurrentTask: () => Promise<void>;
  toggleTaskModal: () => void;

  // Task CRUD operations
  createTask: (data: Partial<Task>, taskListId: string) => Promise<Task>;
  getTask: (spaceID: string) => Promise<Task>;
  updateTask: (id: string, data: Partial<Task>) => Promise<Task>;
  deleteTask: (id: string) => Promise<void>;

  // Helper functions
  isCurrentTaskList: (taskListId: string) => boolean;
  hasTaskListAccess: (taskListId: string) => boolean;
  isCurrentTask: (taskId: string) => boolean;
  hasTaskAccess: (taskId: string) => boolean;
}

// Create context with default values
const TaskContext = createContext<TaskContextType | undefined>(undefined);

// Task and TaskList provider component
export function TaskProvider({
  children,
  spaceId,
}: {
  children: ReactNode;
  spaceId: string | any 
}) {
  // TaskList states
  const [currentTaskList, setCurrentTaskList] = useState<TaskList | null>(null);
  const [taskLists, setTaskLists] = useState<TaskList[]>([]);
  const [isTaskListLoading, setIsLoadingTaskList] = useState(true);
  const [isTaskListModalOpen, setIsTaskListModalOpen] = useState(false);
  const [taskListError, setTaskListError] = useState<string | null>(null);

  // Task states
  const [currentTask, setCurrentTask] = useState<Task | null>(null);
  const [tasks, setTasks] = useState<Task[]>([]);
  const [isTaskLoading, setIsLoadingTask] = useState(false); // Tasks load after TaskLists
  const [isTaskModalOpen, setIsTaskModalOpen] = useState(false);
  const [taskError, setTaskError] = useState<string | null>(null);

  // Initialize task lists and tasks when spaceId or currentTaskList changes
  useEffect(() => {
    if (spaceId) {
      initializeTaskLists(spaceId);
    } else {
      setTaskLists([]);
      setCurrentTaskList(null);
      setIsLoadingTaskList(false);
    }
  }, [spaceId]);

  useEffect(() => {
    if (currentTaskList) {
      initializeTasks(currentTaskList.id);
    } else {
      setTasks([]);
      setCurrentTask(null);
      setIsLoadingTask(false);
    }
  }, [currentTaskList]);

  // --- TaskList Management ---

  const initializeTaskLists = async (currentSpaceId: string) => {
    try {
      setIsLoadingTaskList(true);
      setTaskListError(null);

      const spaceTaskLists = await api.getTaskLists(currentSpaceId);
      setTaskLists(spaceTaskLists);

      const savedTaskListId = localStorage.getItem(`currentTaskListId_space_${currentSpaceId}`);
      let initialTaskList: TaskList | null = null;

      if (savedTaskListId && spaceTaskLists.length > 0) {
        initialTaskList = spaceTaskLists.find((tl) => tl.id === savedTaskListId) || spaceTaskLists[0];
      } else if (spaceTaskLists.length > 0) {
        initialTaskList = spaceTaskLists[0];
      }

      setCurrentTaskList(initialTaskList);
      if (initialTaskList) {
        localStorage.setItem(`currentTaskListId_space_${currentSpaceId}`, initialTaskList.id);
      }
    } catch (error) {
      console.error("Failed to initialize task lists:", error);
      setTaskListError("Failed to load task lists");
      setCurrentTaskList(null);
      setTaskLists([]);
    } finally {
      setIsLoadingTaskList(false);
    }
  };

  const changeTaskList = async (taskListId: string) => {
    if (!spaceId) {
      setTaskListError("No space selected.");
      return;
    }
    try {
      setIsLoadingTaskList(true);
      setTaskListError(null);

      let taskList = taskLists.find((tl) => tl.id === taskListId);

      if (!taskList) {
        taskList = await api.getTaskList(taskListId);
      }

      setCurrentTaskList(taskList);
      localStorage.setItem(`currentTaskListId_space_${spaceId}`, taskListId);
    } catch (error) {
      console.error("Failed to change task list:", error);
      setTaskListError("Failed to change task list");
    } finally {
      setIsLoadingTaskList(false);
    }
  };

  const refreshTaskLists = async (currentSpaceId: string) => {
    try {
      setTaskListError(null);
      const spaceTaskLists = await api.getTaskLists(currentSpaceId);
      setTaskLists(spaceTaskLists);

      if (currentTaskList) {
        const updatedCurrentTaskList = spaceTaskLists.find((tl) => tl.id === currentTaskList.id);
        if (updatedCurrentTaskList) {
          setCurrentTaskList(updatedCurrentTaskList);
        } else {
          const newCurrent = spaceTaskLists.length > 0 ? spaceTaskLists[0] : null;
          setCurrentTaskList(newCurrent);
          if (newCurrent) {
            localStorage.setItem(`currentTaskListId_space_${currentSpaceId}`, newCurrent.id);
          } else {
            localStorage.removeItem(`currentTaskListId_space_${currentSpaceId}`);
          }
        }
      }
    } catch (error) {
      console.error("Failed to refresh task lists:", error);
      setTaskListError("Failed to refresh task lists");
    }
  };

  const refreshCurrentTaskList = async () => {
    if (!currentTaskList) return;

    try {
      setTaskListError(null);
      const updatedTaskList = await api.getTaskList(currentTaskList.id);
      setCurrentTaskList(updatedTaskList);

      setTaskLists((prev) => prev.map((tl) => (tl.id === updatedTaskList.id ? updatedTaskList : tl)));
    } catch (error) {
      console.error("Failed to refresh current task list:", error);
      setTaskListError("Failed to refresh task list");
    }
  };

  const createTaskList = async (data: Partial<TaskList>, currentSpaceId: string): Promise<TaskList> => {
    try {
      setTaskListError(null);
      const newTaskList = await api.createTaskList({ ...data, spaceId: currentSpaceId });

      setTaskLists((prev) => [...prev, newTaskList]);
      setCurrentTaskList(newTaskList);
      localStorage.setItem(`currentTaskListId_space_${currentSpaceId}`, newTaskList.id);

      return newTaskList;
    } catch (error) {
      console.error("Failed to create task list:", error);
      setTaskListError("Failed to create task list");
      throw error;
    }
  };

  const getTaskList = async (spaceId: string): Promise<TaskList> => {
    try {
      setTaskError(null);
      const newTaskList = await api.getTaskList(spaceId); // Ensure spaceId is passed

     setTaskLists((prev) => [...prev, newTaskList]);
      setCurrentTaskList(newTaskList);
      localStorage.setItem(`currentTaskListId_space_${spaceId}`, newTaskList.id);

      return newTaskList;
    } catch (error) {
      console.error("Failed to create task list:", error);
      setTaskListError("Failed to create task list");
      throw error;
    }
  };


  const updateTaskList = async (id: string, data: Partial<TaskList>): Promise<TaskList> => {
    try {
      setTaskListError(null);
      const updatedTaskList = await api.updateTaskList(id, data);

      setTaskLists((prev) => prev.map((tl) => (tl.id === id ? updatedTaskList : tl)));

      if (currentTaskList?.id === id) {
        setCurrentTaskList(updatedTaskList);
      }

      return updatedTaskList;
    } catch (error) {
      console.error("Failed to update task list:", error);
      setTaskListError("Failed to update task list");
      throw error;
    }
  };

  const deleteTaskList = async (id: string): Promise<void> => {
    try {
      setTaskListError(null);
      await api.deleteTaskList(id);

      const updatedTaskLists = taskLists.filter((tl) => tl.id !== id);
      setTaskLists(updatedTaskLists);

      if (currentTaskList?.id === id) {
        const newCurrent = updatedTaskLists.length > 0 ? updatedTaskLists[0] : null;
        setCurrentTaskList(newCurrent);
        if (newCurrent && spaceId) {
          localStorage.setItem(`currentTaskListId_space_${spaceId}`, newCurrent.id);
        } else if (spaceId) {
          localStorage.removeItem(`currentTaskListId_space_${spaceId}`);
        }
      }
    } catch (error) {
      console.error("Failed to delete task list:", error);
      setTaskListError("Failed to delete task list");
      throw error;
    }
  };

  const isCurrentTaskList = (taskListId: string): boolean => {
    return currentTaskList?.id === taskListId;
  };

  const hasTaskListAccess = (taskListId: string): boolean => {
    return taskLists.some((tl) => tl.id === taskListId);
  };

  function toggleTaskListModal() {
    setIsTaskListModalOpen(!isTaskListModalOpen);
  }

  // --- Task Management ---

  const initializeTasks = async (currentTaskListId: string) => {
    try {
      setIsLoadingTask(true);
      setTaskError(null);

      const taskListTasks = await api.getTasks(currentTaskListId);
      setTasks(taskListTasks);

      // Optionally, set the first task as current
      setCurrentTask(taskListTasks.length > 0 ? taskListTasks[0] : null);
    } catch (error) {
      console.error("Failed to initialize tasks:", error);
      setTaskError("Failed to load tasks");
      setCurrentTask(null);
      setTasks([]);
    } finally {
      setIsLoadingTask(false);
    }
  };

  const refreshTasks = async (currentTaskListId: string) => {
    try {
      setTaskError(null);
      const taskListTasks = await api.getTasks(currentTaskListId);
      setTasks(taskListTasks);

      if (currentTask) {
        const updatedCurrentTask = taskListTasks.find((t) => t.id === currentTask.id);
        if (updatedCurrentTask) {
          setCurrentTask(updatedCurrentTask);
        } else {
          setCurrentTask(taskListTasks.length > 0 ? taskListTasks[0] : null);
        }
      }
    } catch (error) {
      console.error("Failed to refresh tasks:", error);
      setTaskError("Failed to refresh tasks");
    }
  };

  const refreshCurrentTask = async () => {
    if (!currentTask) return;

    try {
      setTaskError(null);
      const updatedTask = await api.getTask(currentTask.id);
      setCurrentTask(updatedTask);

      setTasks((prev) => prev.map((t) => (t.id === updatedTask.id ? updatedTask : t)));
    } catch (error) {
      console.error("Failed to refresh current task:", error);
      setTaskError("Failed to refresh task");
    }
  };

  const createTask = async (data: Partial<Task>, taskListId: string): Promise<Task> => {
    try {
      setTaskError(null);
      const newTask = await api.createTask({ ...data, listId: taskListId, spaceId: spaceId! }); // Ensure spaceId is passed

      setTasks((prev) => [...prev, newTask]);
      setCurrentTask(newTask);

      return newTask;
    } catch (error) {
      console.error("Failed to create task:", error);
      setTaskError("Failed to create task");
      throw error;
    }
  };

  const getTask = async (taskListId: string): Promise<Task> => {
    try {
      setTaskError(null);
      const task = await api.getTask(taskListId); // Ensure spaceId is passed

     setTasks((prev) => [...prev, task]);
      setCurrentTask(task);

      return task;
    } catch (error) {
      console.error("Failed to create task:", error);
      setTaskError("Failed to create task");
      throw error;
    }
  };

  const updateTask = async (id: string, data: Partial<Task>): Promise<Task> => {
    try {
      setTaskError(null);
      const updatedTask = await api.updateTask(id, data);

      setTasks((prev) => prev.map((t) => (t.id === id ? updatedTask : t)));

      if (currentTask?.id === id) {
        setCurrentTask(updatedTask);
      }

      return updatedTask;
    } catch (error) {
      console.error("Failed to update task:", error);
      setTaskError("Failed to update task");
      throw error;
    }
  };

  const deleteTask = async (id: string): Promise<void> => {
    try {
      setTaskError(null);
      await api.deleteTask(id);

      const updatedTasks = tasks.filter((t) => t.id !== id);
      setTasks(updatedTasks);

      if (currentTask?.id === id) {
        setCurrentTask(updatedTasks.length > 0 ? updatedTasks[0] : null);
      }
    } catch (error) {
      console.error("Failed to delete task:", error);
      setTaskError("Failed to delete task");
      throw error;
    }
  };

  const isCurrentTask = (taskId: string): boolean => {
    return currentTask?.id === taskId;
  };

  const hasTaskAccess = (taskId: string): boolean => {
    return tasks.some((t) => t.id === taskId);
  };

  function toggleTaskModal() {
    setIsTaskModalOpen(!isTaskModalOpen);
  }

  const taskContextValue: TaskContextType = {
    // TaskList states
    currentTaskList,
    taskLists,
    isTaskListLoading,
    isTaskListModalOpen,
    taskListError,

    // Task states
    currentTask,
    tasks,
    isTaskLoading,
    isTaskModalOpen,
    taskError,

    // TaskList management functions
    setCurrentTaskList,
    changeTaskList,
    refreshTaskLists,
    refreshCurrentTaskList,
    toggleTaskListModal,

    // TaskList CRUD operations
    createTaskList,
    getTaskList,
    updateTaskList,
    deleteTaskList,

    // Task management functions
    setCurrentTask,
    refreshTasks,
    refreshCurrentTask,
    toggleTaskModal,

    // Task CRUD operations
    createTask,
    getTask,
    updateTask,
    deleteTask,

    // Helper functions
    isCurrentTaskList,
    hasTaskListAccess,
    isCurrentTask,
    hasTaskAccess,
  };

  return <TaskContext.Provider value={taskContextValue}>{children}</TaskContext.Provider>;
}

// Custom hook to use task and task list context
export const useTaskManagement = () => {
  const context = useContext(TaskContext);
  if (context === undefined) {
    throw new Error("useTaskManagement must be used within a TaskProvider");
  }
  return context;
};

// Additional hooks for specific use cases
export const useTaskListData = () => {
  const { currentTaskList, taskLists, isTaskListLoading, taskListError, refreshTaskLists } = useTaskManagement();
  return { currentTaskList, taskLists, isTaskListLoading, taskListError, refreshTaskLists };
};

export const useTaskListActions = () => {
  const {
        currentTaskList,
    taskLists,
    isTaskListLoading,
    isTaskListModalOpen,
    taskListError,

    // Task states
    currentTask,
    tasks,
    isTaskLoading,
    isTaskModalOpen,
    taskError,
    changeTaskList,
    getTaskList,
    createTaskList,
    updateTaskList,
    deleteTaskList,
    refreshTaskLists,
    refreshCurrentTaskList,
    toggleTaskListModal,
  } = useTaskManagement();

  return {
        currentTaskList,
    taskLists,
    isTaskListLoading,
    isTaskListModalOpen,
    taskListError,

    // Task states
    currentTask,
    tasks,
    isTaskLoading,
    isTaskModalOpen,
    taskError,
    changeTaskList,
    getTaskList,
    createTaskList,
    updateTaskList,
    deleteTaskList,
    refreshTaskLists,
    refreshCurrentTaskList,
    toggleTaskListModal,
  };
};

export const useTaskData = () => {
  const { currentTask, tasks, isTaskLoading, taskError, refreshTasks } = useTaskManagement();
  return { currentTask, tasks, isTaskLoading, taskError, refreshTasks };
};

export const useTaskActions = () => {
  const {    currentTaskList,
    taskLists,
    isTaskListLoading,
    isTaskListModalOpen,
    taskListError,

    // Task states
    currentTask,
    tasks,
    isTaskLoading,
    isTaskModalOpen,
    taskError, createTask, getTask, updateTask, deleteTask, refreshTasks, refreshCurrentTask, toggleTaskModal } =
    useTaskManagement();

  return {    currentTaskList,
    taskLists,
    isTaskListLoading,
    isTaskListModalOpen,
    taskListError,

    // Task states
    currentTask,
    tasks,
    isTaskLoading,
    isTaskModalOpen,
    taskError, createTask, getTask, updateTask, deleteTask, refreshTasks, refreshCurrentTask, toggleTaskModal };
};