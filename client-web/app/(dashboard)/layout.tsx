import type React from "react"
import { Sidebar } from "@/components/layout/sidebar"
import { Header } from "@/components/layout/header"

// This would normally come from an API call
const mockTeams = [
  {
    id: "1",
    name: "Marketing Team",
    color: "#4f46e5",
    spaces: [
      { id: "1", name: "Campaign Planning", color: "#10b981", isPrivate: false, teamId: "1" },
      { id: "2", name: "Content Calendar", color: "#f59e0b", isPrivate: false, teamId: "1" },
    ],
  },
  {
    id: "2",
    name: "Engineering",
    color: "#ef4444",
    spaces: [
      { id: "3", name: "Product Roadmap", color: "#3b82f6", isPrivate: false, teamId: "2" },
      { id: "4", name: "Bug Tracking", color: "#ec4899", isPrivate: false, teamId: "2" },
    ],
  },
]

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <div className="flex h-screen bg-gray-100">
      <Sidebar teams={mockTeams} />
      <div className="flex-1 flex flex-col overflow-hidden">
        <Header />
        <main className="flex-1 overflow-auto p-4">{children}</main>
      </div>
    </div>
  )
}
