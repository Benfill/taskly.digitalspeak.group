import { NextResponse } from "next/server"
import { cookies } from "next/headers"

// Mock logout API for development/preview
export async function POST() {
  // Clear the JWT cookie
  cookies().delete("jwt")

  return NextResponse.json({ success: true })
}
