"use client";

import type React from "react";
import { Sidebar } from "@/components/layout/sidebar";
import { Header } from "@/components/layout/header";
import { useWorkspace, WorkspaceProvider } from "@/lib/workspaceContext";
import WorkspaceModal from "@/components/workspace/workspace-creation-modal";
import { SpaceProvider, useSpace } from "@/lib/SpaceContext";
import { TaskProvider } from "@/lib/taskContext";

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
  const { isWorkspaceModalOpen, currentWorkspaceId } = useWorkspace(); // Now this is inside the provider's scope

  return (
    <SpaceProvider workspaceId={currentWorkspaceId} >
      <TaskProvider spaceId={() => {
        const {currentSpace} = useSpace()
        return currentSpace?.id;
      }}>
      <div className="bg-gray-100">
        <Header />
        <div className="flex">
          <Sidebar />
          <div className="flex-1 flex flex-col overflow-hidden">
            {isWorkspaceModalOpen && <WorkspaceModal />}
            <main className="flex-1 overflow-auto p-4">{children}</main>
          </div>
        </div>
      </div>

      </TaskProvider>
    </SpaceProvider>
  );
}