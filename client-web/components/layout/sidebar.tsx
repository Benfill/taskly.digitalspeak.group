"use client"

import { useState } from "react"
import Link from "next/link"
import { usePathname } from "next/navigation"
import { ChevronDown, ChevronRight, Plus, Settings, Users, Inbox, Calendar, Clock, BarChart2, Home } from "lucide-react"
import { cn } from "@/lib/utils"
import type { Team } from "@/lib/api"
import { Button } from "@/components/ui/button"

interface SidebarProps {
  teams: Team[]
}

export function Sidebar({ teams }: SidebarProps) {
  const pathname = usePathname()
  const [expandedTeams, setExpandedTeams] = useState<Record<string, boolean>>({})
  const [expandedSpaces, setExpandedSpaces] = useState<Record<string, boolean>>({})

  const toggleTeam = (teamId: string) => {
    setExpandedTeams((prev) => ({
      ...prev,
      [teamId]: !prev[teamId],
    }))
  }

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
            <h3 className="text-sm font-semibold text-gray-500">TEAMS</h3>
            <Button variant="ghost" size="icon" className="h-5 w-5">
              <Plus size={14} />
            </Button>
          </div>

          <div className="mt-1 space-y-1">
            {teams.map((team) => (
              <div key={team.id}>
                <button
                  onClick={() => toggleTeam(team.id)}
                  className="w-full flex items-center justify-between px-3 py-2 text-sm font-medium rounded-md hover:bg-gray-100"
                >
                  <div className="flex items-center gap-2">
                    <div className="w-3 h-3 rounded-sm" style={{ backgroundColor: team.color }} />
                    <span>{team.name}</span>
                  </div>
                  {expandedTeams[team.id] ? <ChevronDown size={16} /> : <ChevronRight size={16} />}
                </button>

                {expandedTeams[team.id] && (
                  <div className="ml-4 mt-1 space-y-1">
                    {team.spaces.map((space) => (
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
          <Link href="/team" className="flex items-center gap-2 text-sm text-gray-600 hover:text-gray-900">
            <Users size={16} />
            <span>Team</span>
          </Link>
        </div>
      </div>
    </div>
  )
}
