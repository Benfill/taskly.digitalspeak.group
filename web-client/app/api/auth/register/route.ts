import { NextResponse } from "next/server"
import { cookies } from "next/headers"

// Mock register API for development/preview
export async function POST(request: Request) {
  try {
    const body = await request.json()
    const { email, password, fullName } = body

    // Basic validation
    if (!email || !email.includes("@")) {
      return NextResponse.json({ message: "Invalid email format" }, { status: 400 })
    }

    if (!fullName) {
      return NextResponse.json({ message: "Full name is required" }, { status: 400 })
    }

    if (!password || password.length < 6) {
      return NextResponse.json({ message: "Password must be at least 6 characters" }, { status: 400 })
    }

    // Mock user data
    const userData = {
      id: "user1",
      email,
      fullName,
      role: "MEMBER" as const,
    }

    // Set a mock JWT cookie
    cookies().set({
      name: "jwt",
      value: "mock-jwt-token",
      httpOnly: true,
      path: "/",
      secure: process.env.NODE_ENV === "production",
      maxAge: 60 * 60 * 24 * 7, // 1 week
    })

    return NextResponse.json(userData)
  } catch (error) {
    console.error("Registration error:", error)
    return NextResponse.json({ message: "Internal server error" }, { status: 500 })
  }
}
