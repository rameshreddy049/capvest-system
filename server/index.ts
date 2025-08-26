import "dotenv/config";
import express from "express";
import cors from "cors";
import { handleDemo } from "./routes/demo";

// CapVest API routes
import {
  handleLogin,
  handleGetLicenseTypes,
  handleRefreshToken,
  handleValidateMFA,
  handleGetCurrentUser
} from "./routes/auth";
import {
  handleGetKPIs,
  handleGetApprovals,
  handleApprovalAction,
  handleGetRecentActivity
} from "./routes/dashboard";
import {
  handleGetMenuItems,
  handleGetPermissions,
  handleGetBreadcrumb
} from "./routes/navigation";
import {
  handleGetNotifications,
  handleMarkNotificationRead,
  handleMarkAllNotificationsRead,
  handleDeleteNotification,
  handleCreateNotification,
} from "./routes/notifications";

export function createServer() {
  const app = express();

  // Middleware
  app.use(cors());
  app.use(express.json());
  app.use(express.urlencoded({ extended: true }));

  // Legacy routes
  app.get("/api/ping", (_req, res) => {
    const ping = process.env.PING_MESSAGE ?? "ping";
    res.json({ message: ping });
  });
  app.get("/api/demo", handleDemo);

  // Authentication routes
  app.post("/api/auth/login", handleLogin);
  app.get("/api/auth/license-types", handleGetLicenseTypes);
  app.post("/api/auth/refresh", handleRefreshToken);
  app.post("/api/auth/validate-mfa", handleValidateMFA);
  app.get("/api/auth/me", handleGetCurrentUser);

  // Dashboard routes
  app.get("/api/dashboard/kpis", handleGetKPIs);
  app.get("/api/dashboard/approvals", handleGetApprovals);
  app.post("/api/dashboard/approvals/:id/action", handleApprovalAction);
  app.get("/api/dashboard/recent-activity", handleGetRecentActivity);

  // Navigation routes
  app.get("/api/navigation/menu", handleGetMenuItems);
  app.get("/api/navigation/permissions", handleGetPermissions);
  app.get("/api/navigation/breadcrumb", handleGetBreadcrumb);

  // Notification routes
  app.get("/api/notifications", handleGetNotifications);
  app.post("/api/notifications/:id/read", handleMarkNotificationRead);
  app.post("/api/notifications/mark-all-read", handleMarkAllNotificationsRead);
  app.delete("/api/notifications/:id", handleDeleteNotification);
  app.post("/api/notifications", handleCreateNotification);

  // Placeholder routes for future modules
  app.get("/api/masters/*", (_req, res) => {
    res.json({
      success: false,
      message: "Masters module API coming soon"
    });
  });

  app.get("/api/transactions/*", (_req, res) => {
    res.json({
      success: false,
      message: "Transactions module API coming soon"
    });
  });

  app.get("/api/uploads/*", (_req, res) => {
    res.json({
      success: false,
      message: "File upload module API coming soon"
    });
  });

  app.get("/api/reports/*", (_req, res) => {
    res.json({
      success: false,
      message: "Reports module API coming soon"
    });
  });

  // Global error handler
  app.use((err: any, _req: express.Request, res: express.Response, _next: express.NextFunction) => {
    console.error('Server error:', err);
    res.status(500).json({
      success: false,
      message: 'Internal server error'
    });
  });

  return app;
}
