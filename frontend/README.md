# Wealth Management Platform - Frontend

React-based web UI for the Wealth Management Platform built with Vite, TypeScript, and Tailwind CSS.

## Features

- **Dashboard**: Overview of portfolio performance, allocations, and alerts
- **Portfolios**: Manage investment portfolios and holdings
- **Advisors**: View and manage advisor profiles and book of business
- **Analytics**: Performance tracking and client segmentation analysis
- **Authentication**: JWT-based authentication with persistent session storage
- **Responsive Design**: Mobile-friendly interface using Tailwind CSS
- **Real-time Charts**: Interactive performance charts using Recharts

## Tech Stack

- **Framework**: React 18 with TypeScript
- **Build Tool**: Vite
- **Styling**: Tailwind CSS
- **State Management**: Zustand
- **API Client**: Axios
- **Charts**: Recharts
- **Routing**: React Router v6

## Getting Started

### Prerequisites

- Node.js 18+
- npm or yarn

### Installation

```bash
cd frontend
npm install
```

### Development

```bash
npm run dev
```

Server starts on http://localhost:3000 with API proxy to http://localhost:8080

### Build

```bash
npm run build
```

Outputs optimized build to `dist/` directory.

### Preview

```bash
npm run preview
```

### Linting

```bash
npm run lint
```

### Formatting

```bash
npm run format
```

## Environment Variables

- `VITE_API_BASE_URL`: Backend API base URL (default: http://localhost:8080)
- `VITE_APP_NAME`: Application name display (default: Wealth Management Platform)
- `VITE_ENV`: Environment (development, production)

## Project Structure

```
frontend/
├── src/
│   ├── components/        # Reusable React components
│   ├── pages/            # Page components (Dashboard, Portfolios, etc.)
│   ├── services/         # API client and services
│   ├── store/           # Zustand state stores
│   ├── App.tsx          # Root component
│   ├── main.tsx         # Entry point
│   └── index.css        # Global styles
├── public/              # Static assets
├── vite.config.ts       # Vite configuration
├── tsconfig.json        # TypeScript configuration
├── tailwind.config.js   # Tailwind CSS configuration
└── package.json         # Dependencies
```

## API Integration

All API calls are made through the `apiClient` service which:
- Handles JWT token injection in Authorization headers
- Intercepts 401 responses to logout users
- Proxies requests to backend API

## Deployment

### Docker

```dockerfile
# See Dockerfile in this directory
docker build -t wealth-management-frontend:1.0.0 .
docker run -p 3000:3000 wealth-management-frontend:1.0.0
```

### Render

Deployed to Render as static site:
- Build command: `npm run build`
- Start command: `npm run preview`
- Environment: Node.js

## Testing

```bash
npm test
```

## License

MIT
