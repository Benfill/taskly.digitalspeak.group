import { NextResponse } from "next/server"

// This is a mock API route for development/preview
export async function GET() {
  // During development, we'll return a 401 to indicate not authenticated
  // This prevents the error from the HTML response
  return NextResponse.json({ message: "Not authenticated" }, { status: 401 })
}
