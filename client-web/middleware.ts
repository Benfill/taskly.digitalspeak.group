import { NextResponse } from "next/server"
import type { NextRequest } from "next/server"

export function middleware(request: NextRequest) {
  // Get the path of the request
  const path = request.nextUrl.pathname

  // Define public paths that don't require authentication
  const isPublicPath = path === "/login" || path === "/register" || path === "/forgot-password"

  // Get the JWT token from the cookies
  const token = request.cookies.get("jwt")?.value

  // If the user is on a public path and has a token, redirect to dashboard
  if (isPublicPath && token) {
    return NextResponse.redirect(new URL("/dashboard", request.url))
  }

  // If the user is not on a public path and doesn't have a token, redirect to login
  // Skip API routes to prevent redirect loops
  if (!isPublicPath && !token && !path.startsWith("/api/")) {
    return NextResponse.redirect(new URL("/login", request.url))
  }

  // Otherwise, continue with the request
  return NextResponse.next()
}

// Update the matcher to exclude API routes
export const config = {
  matcher: ["/((?!_next/static|_next/image|favicon.ico).*)"],
}
