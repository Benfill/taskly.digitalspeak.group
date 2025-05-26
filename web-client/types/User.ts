export interface User {
  id: string
  email: string
  fullName: string
  role: "ADMIN" | "DEVELOPER" | "MEMBER" | "GUEST"
  profilePicture?: string
}