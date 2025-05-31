"use client"

import type React from "react"
import { useState } from "react"
import Link from "next/link"
import { useAuth } from "@/lib/auth"
import { Search, Bell, HelpCircle, Plus, Zap, Grid3X3 } from "lucide-react"
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar"
import { Button } from "@/components/ui/button"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu"
import { Input } from "@/components/ui/input"
import { useRouter } from "next/navigation"
import Loader from "../loader"

export function Header() {
  const { isLoading, user, logout} = useAuth()
  const [searchQuery, setSearchQuery] = useState("")
  const router = useRouter();

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    console.log("Searching for:", searchQuery)
  }

  const getInitials = (name: string) => {
    return name
      .split(" ")
      .map((part) => part[0])
      .join("")
      .toUpperCase()
  }

  const handleLogout = async ()=> {
    try{
      await logout()
    }catch (e){
      console.error(e);
    }finally{
        router.push("/");
    }
  }

  if(isLoading) {
    return <Loader/>
  }

  return (
    <header className="h-12 bg-gray-900 border-b border-gray-700 flex items-center justify-between px-4">
      {/* Left side - Logo */}
      <div className="flex items-center">
        <Link href="/dashboard" className="flex items-center gap-2 font-bold text-lg">
          <div className="w-6 h-6 bg-purple-600 rounded flex items-center justify-center">
            <span className="text-white text-xs font-bold">T</span>
          </div>
        </Link>
      </div>

      {/* Center - Search */}
      <div className="flex-1 max-w-md mx-4">
        <form onSubmit={handleSearch} className="relative">
          <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-gray-400" />
          <Input
            type="search"
            placeholder="Search..."
            className="w-full pl-10 pr-4 py-1.5 bg-gray-800 border-gray-600 text-gray-100 placeholder-gray-400 rounded-md text-sm focus:bg-gray-700 focus:border-gray-500 transition-colors h-8"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </form>
      </div>

      {/* Right side - Actions and User */}
      <div className="flex items-center gap-1">
        {/* AI Button */}
        <Button 
          variant="ghost" 
          size="sm"
          className="text-gray-300 hover:text-white hover:bg-gray-700 px-2 py-1 text-sm rounded h-8 gap-1"
        >
          <Zap className="h-3 w-3" />
          AI
        </Button>

        {/* New Button */}
        <Button 
          variant="ghost" 
          size="sm"
          className="text-gray-300 hover:text-white hover:bg-gray-700 px-2 py-1 text-sm rounded h-8 gap-1"
        >
          <Plus className="h-3 w-3" />
          New
        </Button>

        {/* Icon Buttons */}
        <Button 
          variant="ghost" 
          size="sm"
          className="text-gray-300 hover:text-white hover:bg-gray-700 p-1 rounded h-8 w-8"
        >
          <HelpCircle className="h-4 w-4" />
        </Button>

        <Button 
          variant="ghost" 
          size="sm"
          className="text-gray-300 hover:text-white hover:bg-gray-700 p-1 rounded h-8 w-8"
        >
          <Bell className="h-4 w-4" />
        </Button>

        {/* Grid/Apps Button */}
        <Button 
          variant="ghost" 
          size="sm"
          className="text-gray-300 hover:text-white hover:bg-gray-700 p-1 rounded h-8 w-8"
        >
          <Grid3X3 className="h-4 w-4" />
        </Button>

        {/* User Avatar */}
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" className="relative h-8 w-8 rounded-full ml-1 hover:bg-gray-700 p-0">
              <Avatar className="h-7 w-7">
                <AvatarImage 
                  src={user?.profilePicture || "/placeholder.svg"} 
                  alt={user?.fullName || ""} 
                />
                <AvatarFallback className="bg-purple-600 text-white text-xs">
                  {user?.fullName ? getInitials(user.fullName) : "U"}
                </AvatarFallback>
              </Avatar>
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent 
            align="end" 
            className="bg-gray-800 border-gray-600 text-gray-100 w-48"
          >
            <DropdownMenuLabel className="text-gray-200">My Account</DropdownMenuLabel>
            <DropdownMenuSeparator className="bg-gray-600" />
            <DropdownMenuItem asChild className="text-gray-300 hover:bg-gray-700 hover:text-white">
              <Link href="/profile">Profile</Link>
            </DropdownMenuItem>
            <DropdownMenuItem asChild className="text-gray-300 hover:bg-gray-700 hover:text-white">
              <Link href="/settings">Settings</Link>
            </DropdownMenuItem>
            <DropdownMenuSeparator className="bg-gray-600" />
            <DropdownMenuItem 
              onClick={handleLogout}
              className="text-gray-300 hover:bg-gray-700 hover:text-white"
            >
              Log out
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
    </header>
  )
}