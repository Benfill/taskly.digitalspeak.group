# Taskly Web Client

## Overview

The Taskly Web Client is a modern Next.js frontend application that provides a comprehensive user interface for the Taskly workspace management platform. It offers a ClickUp-like experience with intuitive workspace management, task tracking, and collaboration features.

## Features

- **Modern UI/UX:** Clean, responsive design optimized for productivity
- **Workspace Management:** Create and manage multiple workspaces
- **Task Management:** Create, edit, and organize tasks with custom attributes
- **Dynamic Views:** Multiple task views (List, Board, Calendar, Gantt)
- **Real-time Updates:** Live task updates and notifications
- **User Authentication:** Secure login and registration flows
- **Role-based Access:** Different UI experiences for Admin and Member roles
- **Custom Fields:** Dynamic task attributes and custom field support
- **Time Tracking:** Built-in time tracking with reporting
- **Search & Filters:** Advanced task filtering and search capabilities
- **Responsive Design:** Optimized for desktop, tablet, and mobile devices

## Prerequisites

- Node.js 18+ and npm/yarn
- Taskly Auth Service (running on port 8081)
- Taskly API Service (running on port 8080)

## Getting Started

### 1. Installation

```bash
# Navigate to the web-client directory
cd web-client

# Install dependencies
npm install
# or
yarn install
```

### 2. Environment Configuration

Create a `.env.local` file in the root directory:

```env
# API Configuration
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080

# Application Configuration
NEXT_PUBLIC_APP_NAME=Taskly
NEXT_PUBLIC_APP_VERSION=1.0.0

# Optional: Analytics and monitoring
NEXT_PUBLIC_GA_ID=your-google-analytics-id
```

### 3. Start Development Server

⚠️ **Important:** Ensure both Auth Service (port 8081) and API Service (port 8080) are running before starting the web client.

```bash
# Start the development server
npm run dev
# or
yarn dev
```

The application will be available at: `http://localhost:3000`

### 4. Default Login Credentials

Use the pre-seeded admin account to get started:

- **Email:** `admin@gmail.com`
- **Password:** `password`

## Project Structure

```
web-client/
├── public/                     # Static assets
│   ├── icons/                 # Application icons
│   ├── images/                # Static images
│   └── favicon.ico
├── src/
│   ├── app/                   # Next.js App Router
│   │   ├── (auth)/           # Authentication pages
│   │   │   ├── login/
│   │   │   └── register/
│   │   ├── (dashboard)/      # Main application pages
│   │   │   ├── dashboard/
│   │   │   ├── workspaces/
│   │   │   ├── tasks/
│   │   │   └── settings/
│   │   ├── globals.css       # Global styles
│   │   ├── layout.tsx        # Root layout
│   │   └── page.tsx          # Home page
│   ├── components/           # Reusable UI components
│   │   ├── ui/              # Base UI components
│   │   ├── forms/           # Form components
│   │   ├── layout/          # Layout components
│   │   ├── workspace/       # Workspace-specific components
│   │   └── task/            # Task-related components
│   ├── hooks/               # Custom React hooks
│   ├── lib/                 # Utility libraries
│   │   ├── api.ts          # API client configuration
│   │   ├── auth.ts         # Authentication utilities
│   │   ├── utils.ts        # General utilities
│   │   └── validations.ts  # Form validations
│   ├── store/              # State management (Redux/Zustand)
│   ├── types/              # TypeScript type definitions
│   └── styles/             # Additional styling
├── .env.local              # Environment variables
├── .env.example           # Environment template
├── next.config.js         # Next.js configuration
├── package.json
├── tailwind.config.js     # Tailwind CSS configuration
└── tsconfig.json          # TypeScript configuration
```

## Key Features

### Authentication Flow

The application provides secure authentication with the following flow:

1. **Login/Register:** Users authenticate through the auth service
2. **Token Management:** JWT tokens are stored securely and auto-refreshed
3. **Route Protection:** Private routes are protected with authentication middleware
4. **Role-based UI:** Different interfaces for Admin and Member users

### Workspace Management

- **Create Workspaces:** Admin users can create and configure workspaces
- **Workspace Settings:** Customize workspace preferences and permissions
- **Member Management:** Invite and manage workspace members
- **Space Organization:** Create spaces within workspaces for better organization

### Task Management

#### Task Views
- **List View:** Traditional task list with sorting and filtering
- **Board View:** Kanban-style board with drag-and-drop
- **Calendar View:** Calendar-based task scheduling
- **Timeline View:** Gantt chart for project planning

#### Task Features
- **Custom Fields:** Dynamic task attributes based on workspace configuration
- **Status Management:** Custom task statuses with visual indicators
- **Priority Levels:** Task prioritization with color coding
- **Assignments:** Assign tasks to team members
- **Due Dates:** Set and track task deadlines
- **Time Tracking:** Log time spent on tasks
- **Comments:** Collaborate through task comments
- **Attachments:** File uploads and management

### Dashboard

- **Personal Dashboard:** Overview of assigned tasks and recent activity
- **Workspace Analytics:** Task completion rates and productivity metrics
- **Activity Feed:** Real-time updates on workspace activity
- **Quick Actions:** Fast task creation and status updates

## API Integration

The web client integrates with the backend services through a centralized API client

## Styling and UI

The application uses:

- **Tailwind CSS:** Utility-first CSS framework for styling
- **Custom Components:** Reusable UI components with consistent design
- **Responsive Design:** Mobile-first approach with breakpoint-based layouts
- **Dark Mode:** Optional dark theme support
- **Icons:** Lucide React for consistent iconography

### Theme Configuration

```javascript
// tailwind.config.js
module.exports = {
  content: [
    './src/pages/**/*.{js,ts,jsx,tsx,mdx}',
    './src/components/**/*.{js,ts,jsx,tsx,mdx}',
    './src/app/**/*.{js,ts,jsx,tsx,mdx}',
  ],
  theme: {
    extend: {
      colors: {
        primary: {
          50: '#eff6ff',
          500: '#3b82f6',
          600: '#2563eb',
          700: '#1d4ed8',
        },
        gray: {
          50: '#f9fafb',
          100: '#f3f4f6',
          900: '#111827',
        },
      },
    },
  },
  plugins: [],
};
```

## Development

### Available Scripts

```bash
# Development server
npm run dev

# Production build
npm run build

# Start production server
npm start

# Lint code
npm run lint

# Type checking
npm run type-check

# Run tests
npm run test

# Run tests in watch mode
npm run test:watch
```

### Adding New Features

1. **Create Components:** Add new components in the appropriate directory
2. **Define Types:** Add TypeScript interfaces in the `types/` directory
3. **API Integration:** Add API calls in the `lib/api.ts` or create new API modules
4. **State Management:** Use React hooks or your chosen state management solution
5. **Styling:** Use Tailwind classes for consistent styling
6. **Testing:** Write tests for new components and functionality

### Code Quality

- **TypeScript:** Strict type checking enabled
- **ESLint:** Code linting with Next.js recommended rules
- **Prettier:** Code formatting
- **Husky:** Pre-commit hooks for code quality

## Building for Production

### Environment Variables

Create a `.env.production` file for production settings:

```env
NEXT_PUBLIC_API_BASE_URL=https://api.your-domain.com
NEXT_PUBLIC_APP_NAME=Taskly
```

### Build Commands

```bash
# Create production build
npm run build

# Start production server
npm start

# Or export static files
npm run export
```

### Deployment Options

- **Vercel:** Seamless deployment with automatic builds
- **Netlify:** Static site deployment with form handling
- **Docker:** Containerized deployment
- **Traditional Hosting:** Upload built files to any web server

## Performance Optimization

- **Code Splitting:** Automatic code splitting with Next.js
- **Image Optimization:** Built-in Next.js image optimization
- **Caching:** API response caching and browser caching
- **Lazy Loading:** Component and route-based lazy loading
- **Bundle Analysis:** Analyze bundle size with `@next/bundle-analyzer`

## Troubleshooting

### Common Issues

1. **API Connection Failed**
   - Verify backend services are running
   - Check API URLs in environment variables
   - Ensure CORS is configured correctly on the backend

2. **Authentication Issues**
   - Clear browser localStorage and cookies
   - Check token expiration
   - Verify auth service connectivity

3. **Build Errors**
   - Check TypeScript errors: `npm run type-check`
   - Verify all dependencies are installed
   - Check for syntax errors in components

4. **Styling Issues**
   - Ensure Tailwind CSS is properly configured
   - Check for conflicting CSS classes
   - Verify responsive breakpoints

### Development Tips

- Use browser developer tools for debugging
- Check network tab for API call issues
- Use React Developer Tools for component debugging
- Monitor console for JavaScript errors

## Contributing

1. Follow React and Next.js best practices
2. Use TypeScript for type safety
3. Write clean, self-documenting code
4. Add proper error handling
5. Test components thoroughly
6. Follow the established file structure
7. Use consistent naming conventions

## Support

For web client issues:
1. Check browser console for errors
2. Verify backend service connectivity
3. Review network requests in developer tools
4. Check environment variable configuration
5. Ensure proper authentication flow