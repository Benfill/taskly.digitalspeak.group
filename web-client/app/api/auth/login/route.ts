import { NextResponse } from "next/server"
import { cookies } from "next/headers"

// Mock login API for development/preview
export async function POST(request: Request) {
  try {
    const body = await request.json()
    const { email, password } = body

    // In a real app, you would validate credentials against your backend
    // For now, we'll accept any login with a valid email format
    if (!email || !email.includes("@")) {
      return NextResponse.json({ message: "Invalid email format" }, { status: 400 })
    }

    // Mock user data
    const userData = {
      id: "user1",
      email,
      fullName: email.split("@")[0],
      role: "ADMIN" as const,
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
    console.error("Login error:", error)
    return NextResponse.json({ message: "Internal server error" }, { status: 500 })
  }
}
