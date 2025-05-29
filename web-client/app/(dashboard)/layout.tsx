import type React from "react"
import { Sidebar } from "@/components/layout/sidebar"
import { Header } from "@/components/layout/header"
import { WorkspaceProvider } from "@/lib/workspaceContext"



export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode
}) {



  
  return (
    <WorkspaceProvider>
      <div className="bg-gray-100">
        <Header />
        <div className="flex">
          <Sidebar />
          <div className="flex-1 flex flex-col overflow-hidden">
            <main className="flex-1 overflow-auto p-4">{children}</main>
          </div>
        </div>
      </div>
    </WorkspaceProvider>
  )
}
