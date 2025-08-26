import { RequestHandler } from "express";
import { Notification } from "@shared/types";

// Mock notifications data
const mockNotifications: Notification[] = [
  {
    id: '1',
    title: 'New Approval Pending',
    message: 'Investor registration for Rajesh Kumar requires your approval',
    type: 'info',
    userId: '1',
    isRead: false,
    createdAt: new Date('2024-01-15T10:30:00'),
    metadata: {
      entityType: 'investor',
      entityId: 'inv_001',
      action: 'approval_required',
    },
  },
  {
    id: '2',
    title: 'Transaction Failed',
    message: 'Purchase transaction for ₹50,000 failed due to insufficient balance',
    type: 'error',
    userId: '1',
    isRead: false,
    createdAt: new Date('2024-01-15T09:45:00'),
    metadata: {
      entityType: 'transaction',
      entityId: 'txn_001',
      action: 'transaction_failed',
    },
  },
  {
    id: '3',
    title: 'Bulk Upload Completed',
    message: 'Your investor bulk upload has been processed successfully. 250 records were imported.',
    type: 'success',
    userId: '1',
    isRead: false,
    createdAt: new Date('2024-01-15T08:20:00'),
    metadata: {
      entityType: 'upload',
      entityId: 'upload_001',
      action: 'upload_completed',
    },
  },
  {
    id: '4',
    title: 'System Maintenance',
    message: 'Scheduled maintenance will occur tonight from 11 PM to 2 AM IST',
    type: 'warning',
    userId: '1',
    isRead: true,
    createdAt: new Date('2024-01-14T16:00:00'),
    metadata: {
      entityType: 'system',
      action: 'maintenance_notice',
    },
  },
  {
    id: '5',
    title: 'Monthly Report Generated',
    message: 'Your monthly transaction report for December 2023 is ready for download',
    type: 'info',
    userId: '1',
    isRead: true,
    createdAt: new Date('2024-01-14T12:30:00'),
    metadata: {
      entityType: 'report',
      entityId: 'report_dec_2023',
      action: 'report_generated',
    },
  },
  {
    id: '6',
    title: 'KYC Document Uploaded',
    message: 'New KYC documents uploaded for investor Priya Sharma',
    type: 'info',
    userId: '2',
    isRead: false,
    createdAt: new Date('2024-01-15T11:15:00'),
    metadata: {
      entityType: 'investor',
      entityId: 'inv_002',
      action: 'kyc_uploaded',
    },
  },
  {
    id: '7',
    title: 'Password Expiry Warning',
    message: 'Your password will expire in 5 days. Please change it to continue using the system.',
    type: 'warning',
    userId: '2',
    isRead: false,
    createdAt: new Date('2024-01-15T07:00:00'),
    metadata: {
      entityType: 'user',
      action: 'password_expiry_warning',
    },
  },
];

// Extract user info from token (mock implementation)
const getUserFromToken = (authHeader: string | undefined) => {
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return null;
  }

  const token = authHeader.split(' ')[1];
  
  if (!token.startsWith('mock_token_')) {
    return null;
  }

  // Extract user ID from token
  const userId = token.split('_')[2];
  return { id: userId };
};

export const handleGetNotifications: RequestHandler = (req, res) => {
  try {
    const user = getUserFromToken(req.headers.authorization);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Unauthorized'
      });
    }

    const unreadOnly = req.query.unreadOnly === 'true';
    const limit = parseInt(req.query.limit as string) || 50;
    const page = parseInt(req.query.page as string) || 1;

    // Filter notifications for the current user
    let userNotifications = mockNotifications.filter(notification => 
      notification.userId === user.id || !notification.userId // Global notifications
    );

    // Filter unread notifications if requested
    if (unreadOnly) {
      userNotifications = userNotifications.filter(notification => !notification.isRead);
    }

    // Sort by creation date (newest first)
    userNotifications.sort((a, b) => 
      new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );

    // Apply pagination
    const total = userNotifications.length;
    const totalPages = Math.ceil(total / limit);
    const startIndex = (page - 1) * limit;
    const endIndex = startIndex + limit;
    const paginatedNotifications = userNotifications.slice(startIndex, endIndex);

    res.json({
      success: true,
      data: paginatedNotifications,
      total,
      page,
      limit,
      totalPages,
      unreadCount: userNotifications.filter(n => !n.isRead).length,
    });
  } catch (error) {
    console.error('Get notifications error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch notifications'
    });
  }
};

export const handleMarkNotificationRead: RequestHandler = (req, res) => {
  try {
    const user = getUserFromToken(req.headers.authorization);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Unauthorized'
      });
    }

    const { id } = req.params;
    
    const notificationIndex = mockNotifications.findIndex(n => 
      n.id === id && (n.userId === user.id || !n.userId)
    );
    
    if (notificationIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Notification not found'
      });
    }

    // Mark as read
    mockNotifications[notificationIndex].isRead = true;

    res.json({
      success: true,
      message: 'Notification marked as read',
      data: mockNotifications[notificationIndex]
    });
  } catch (error) {
    console.error('Mark notification read error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to mark notification as read'
    });
  }
};

export const handleMarkAllNotificationsRead: RequestHandler = (req, res) => {
  try {
    const user = getUserFromToken(req.headers.authorization);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Unauthorized'
      });
    }

    // Mark all user notifications as read
    let markedCount = 0;
    mockNotifications.forEach((notification, index) => {
      if ((notification.userId === user.id || !notification.userId) && !notification.isRead) {
        mockNotifications[index].isRead = true;
        markedCount++;
      }
    });

    res.json({
      success: true,
      message: `${markedCount} notifications marked as read`,
      data: { markedCount }
    });
  } catch (error) {
    console.error('Mark all notifications read error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to mark all notifications as read'
    });
  }
};

export const handleDeleteNotification: RequestHandler = (req, res) => {
  try {
    const user = getUserFromToken(req.headers.authorization);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Unauthorized'
      });
    }

    const { id } = req.params;
    
    const notificationIndex = mockNotifications.findIndex(n => 
      n.id === id && (n.userId === user.id || !n.userId)
    );
    
    if (notificationIndex === -1) {
      return res.status(404).json({
        success: false,
        message: 'Notification not found'
      });
    }

    // Remove notification
    mockNotifications.splice(notificationIndex, 1);

    res.json({
      success: true,
      message: 'Notification deleted successfully'
    });
  } catch (error) {
    console.error('Delete notification error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to delete notification'
    });
  }
};

export const handleCreateNotification: RequestHandler = (req, res) => {
  try {
    const { title, message, type, userId, metadata } = req.body;
    
    if (!title || !message || !type) {
      return res.status(400).json({
        success: false,
        message: 'Title, message, and type are required'
      });
    }

    const newNotification: Notification = {
      id: `${Date.now()}_${Math.random().toString(36).substr(2, 9)}`,
      title,
      message,
      type,
      userId,
      isRead: false,
      createdAt: new Date(),
      metadata,
    };

    mockNotifications.unshift(newNotification);

    res.status(201).json({
      success: true,
      message: 'Notification created successfully',
      data: newNotification
    });
  } catch (error) {
    console.error('Create notification error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to create notification'
    });
  }
};
