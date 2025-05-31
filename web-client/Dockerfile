# Stage 1: Build the Next.js application
FROM node:22-alpine AS builder

# Set working directory
WORKDIR /app

# Copy package.json and yarn.lock (or package-lock.json)
# to leverage Docker cache for dependencies
COPY package.json yarn.lock* ./

# Install dependencies
RUN yarn install --frozen-lockfile

# Copy the rest of the application code
COPY . .

# Build the Next.js application
# 'standalone' output mode optimizes the image size
ENV NEXT_TELEMETRY_DISABLED 1
RUN yarn build

# Stage 2: Serve the Next.js application
FROM node:22-alpine AS runner

# Set working directory
WORKDIR /app

# The 'standalone' output mode places all necessary files
# including node_modules and the .next folder into a single directory.
COPY --from=builder /app/.next/standalone ./
COPY --from=builder /app/.next/static ./.next/static
COPY --from=builder /app/public ./public

# Expose the port Next.js runs on
EXPOSE 3000

# Set environment variables for production
ENV NODE_ENV production

# Start the Next.js application
CMD ["node", "server.js"]