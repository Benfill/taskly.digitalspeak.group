"use client";

import type React from "react";
import { Sidebar } from "@/components/layout/sidebar";
import { Header } from "@/components/layout/header";
import { useWorkspace, WorkspaceProvider } from "@/lib/workspaceContext";
import WorkspaceModal from "@/components/workspace/workspace-creation-modal";
import { SpaceProvider, useSpace } from "@/lib/SpaceContext";

export default function DashboardLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <WorkspaceProvider>
      <DashboardLayoutContent>{children}</DashboardLayoutContent>
    </WorkspaceProvider>
  );
}

// Create a new component to encapsulate the content that needs the context
function DashboardLayoutContent({ children }: { children: React.ReactNode }) {
const { isWorkspaceModalOpen, currentWorkspaceId } = useWorkspace(); 
  console.log("DashboardLayoutContent - Current Workspace ID:", currentWorkspaceId); // Add this


  return (
    <SpaceProvider workspaceId={currentWorkspaceId} >
      <div className="bg-gray-100">
        <Header />
        <div className="flex">
          <Sidebar />
          <div className="flex-1 flex flex-col overflow-hidden">
            {isWorkspaceModalOpen && <WorkspaceModal />}
            {/* {()=> {
              const { isSpaceModalOpen } = useSpace();

              return isSpaceModalOpen ?? <SpaceMo
            }} */}
            <main className="flex-1 overflow-auto p-4">{children}</main>
          </div>
        </div>
      </div>
    </SpaceProvider>
  );
}