"use client"

import { useEffect, useState } from "react"
import Link from "next/link"
import { usePathname } from "next/navigation"
import { ChevronDown, ChevronRight, Plus, Settings, Users, Inbox, Calendar, Clock, BarChart2, Home } from "lucide-react"
import { cn } from "@/lib/utils"

import { Button } from "@/components/ui/button"
import { Space } from "@/types/Space"
import { WorkspaceSelector } from "../workspace/workspace-selector"
import { api } from "@/lib/api"
import { useWorkspace } from "@/lib/workspaceContext"
import Loader from "../loader"




export function Sidebar() {
  const pathname = usePathname()
  const [spaces, setSpaces] = useState<Space[] | []>([])
  const [expandedSpaces, setExpandedSpaces] = useState<Record<string, boolean>>({})
  const {currentWorkspace, isLoading} = useWorkspace()
  const [loading, setLoading] = useState(false)


  useEffect(() => {
    setLoading(true)
    const fetchSpaces = async ()=> {
      try {
        const resp = await api.getSpaces(currentWorkspace!.id)
        setSpaces(resp)
      } catch (error) {
        
      } finally {
        setLoading(false)
      }
      
    }
    fetchSpaces()
  }, [])


  const toggleSpace = (spaceId: string) => {
    setExpandedSpaces((prev) => ({
      ...prev,
      [spaceId]: !prev[spaceId],
    }))
  }


  return (
    <div className="h-screen w-64 bg-gray-50 border-r flex flex-col">
      <div className="p-4 border-b">
        <Link href="/dashboard" className="flex items-center gap-2 font-bold text-xl">
          <span className="text-primary">Taskly</span>
        </Link>
         <WorkspaceSelector />
      </div>

      <div className="flex-1 overflow-auto p-2">
        <div className="space-y-1">
          <Link
            href="/dashboard"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/dashboard" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Home size={18} />
            <span>Home</span>
          </Link>

          <Link
            href="/inbox"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/inbox" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Inbox size={18} />
            <span>Inbox</span>
          </Link>

          <Link
            href="/calendar"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/calendar" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Calendar size={18} />
            <span>Calendar</span>
          </Link>

          <Link
            href="/time-tracking"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/time-tracking" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <Clock size={18} />
            <span>Time Tracking</span>
          </Link>

          <Link
            href="/reports"
            className={cn(
              "flex items-center gap-2 px-3 py-2 rounded-md text-sm font-medium",
              pathname === "/reports" ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
            )}
          >
            <BarChart2 size={18} />
            <span>Reports</span>
          </Link>
        </div>

        <div className="mt-6">
          <div className="flex items-center justify-between px-3 py-2">
            <h3 className="text-sm font-semibold text-gray-500">SPACES</h3>
            <Button variant="ghost" size="icon" className="h-5 w-5">
              <Plus size={14} />
            </Button>
          </div>

          <div className="mt-1 space-y-1">
            {spaces.map((space) => (
              <div key={space.id}>
                <button
                  onClick={() => toggleSpace(space.id)}
                  className="w-full flex items-center justify-between px-3 py-2 text-sm font-medium rounded-md hover:bg-gray-100"
                >
                  <div className="flex items-center gap-2">
                    <div className="w-3 h-3 rounded-sm" style={{ backgroundColor: space.color }} />
                    <span>{space.name}</span>
                  </div>
                  {expandedSpaces[space.id] ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
                </button>

                {expandedSpaces[space.id] && (
                  <div className="ml-4 mt-1 space-y-1">
                    {spaces.map((space) => (
                      <div key={space.id}>
                        <Link
                          href={`/spaces/${space.id}`}
                          className={cn(
                            "flex items-center justify-between px-3 py-2 text-sm rounded-md",
                            pathname === `/spaces/${space.id}` ? "bg-primary/10 text-primary" : "hover:bg-gray-100",
                          )}
                        >
                          <div className="flex items-center gap-2">
                            <div className="w-2 h-2 rounded-sm" style={{ backgroundColor: space.color }} />
                            <span>{space.name}</span>
                          </div>
                        </Link>
                      </div>
                    ))}
                    <button className="w-full flex items-center gap-2 px-3 py-2 text-xs text-gray-500 hover:bg-gray-100 rounded-md">
                      <Plus size={14} />
                      <span>Add Space</span>
                    </button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>

      <div className="p-4 border-t">
        <div className="flex items-center justify-between">
          <Link href="/settings" className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-900">
            <Settings size={16} />
            <span>Settings</span>
          </Link>
          <Link href="/space" className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-900">
            <Users size={16} />
            <span>Space</span>
          </Link>
        </div>
      </div>
    </div>
  )
}
