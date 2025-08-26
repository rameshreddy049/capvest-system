import { RequestHandler } from "express";
import { MenuItem } from "@shared/types";

// Mock menu items based on user roles and license types
const mockMenuItems: Record<string, MenuItem[]> = {
  'AMC': [
    {
      id: 'dashboard',
      label: 'Dashboard',
      icon: 'Home',
      path: '/dashboard',
      permissions: ['dashboard.read'],
    },
    {
      id: 'masters',
      label: 'Masters',
      icon: 'Database',
      permissions: ['masters.read'],
      children: [
        {
          id: 'investors',
          label: 'Investor Master',
          path: '/masters/investors',
          permissions: ['investors.read'],
        },
        {
          id: 'amc',
          label: 'AMC Master',
          path: '/masters/amc',
          permissions: ['amc.read'],
        },
        {
          id: 'schemes',
          label: 'Scheme Master',
          path: '/masters/schemes',
          permissions: ['schemes.read'],
        },
        {
          id: 'distributors',
          label: 'Distributor Master',
          path: '/masters/distributors',
          permissions: ['distributors.read'],
        },
      ],
    },
    {
      id: 'transactions',
      label: 'Transactions',
      icon: 'CreditCard',
      permissions: ['transactions.read'],
      children: [
        {
          id: 'purchase',
          label: 'Purchase',
          path: '/transactions/purchase',
          permissions: ['transactions.purchase'],
        },
        {
          id: 'redemption',
          label: 'Redemption',
          path: '/transactions/redemption',
          permissions: ['transactions.redemption'],
        },
        {
          id: 'sip',
          label: 'SIP/STP',
          path: '/transactions/sip',
          permissions: ['transactions.sip'],
        },
        {
          id: 'switch',
          label: 'Switch',
          path: '/transactions/switch',
          permissions: ['transactions.switch'],
        },
      ],
    },
    {
      id: 'uploads',
      label: 'File Uploads',
      icon: 'Upload',
      path: '/uploads',
      permissions: ['uploads.read'],
    },
    {
      id: 'approvals',
      label: 'Approvals',
      icon: 'CheckSquare',
      path: '/approvals',
      permissions: ['approvals.read'],
    },
    {
      id: 'reports',
      label: 'Reports & Analytics',
      icon: 'BarChart3',
      permissions: ['reports.read'],
      children: [
        {
          id: 'investor-reports',
          label: 'Investor Reports',
          path: '/reports/investors',
          permissions: ['reports.investors'],
        },
        {
          id: 'transaction-reports',
          label: 'Transaction Reports',
          path: '/reports/transactions',
          permissions: ['reports.transactions'],
        },
        {
          id: 'amc-reports',
          label: 'AMC Reports',
          path: '/reports/amc',
          permissions: ['reports.amc'],
        },
        {
          id: 'regulatory-reports',
          label: 'Regulatory Reports',
          path: '/reports/regulatory',
          permissions: ['reports.regulatory'],
        },
      ],
    },
    {
      id: 'settings',
      label: 'Settings',
      icon: 'Settings',
      permissions: ['settings.read'],
      children: [
        {
          id: 'user-management',
          label: 'User Management',
          path: '/settings/users',
          permissions: ['users.read'],
        },
        {
          id: 'system-config',
          label: 'System Configuration',
          path: '/settings/system',
          permissions: ['system.config'],
        },
        {
          id: 'audit-logs',
          label: 'Audit Logs',
          path: '/settings/audit',
          permissions: ['audit.read'],
        },
      ],
    },
  ],
  'Distributor': [
    {
      id: 'dashboard',
      label: 'Dashboard',
      icon: 'Home',
      path: '/dashboard',
      permissions: ['dashboard.read'],
    },
    {
      id: 'investors',
      label: 'My Investors',
      icon: 'Users',
      path: '/investors',
      permissions: ['investors.read'],
    },
    {
      id: 'transactions',
      label: 'Transactions',
      icon: 'CreditCard',
      permissions: ['transactions.read'],
      children: [
        {
          id: 'purchase',
          label: 'Purchase',
          path: '/transactions/purchase',
          permissions: ['transactions.purchase'],
        },
        {
          id: 'redemption',
          label: 'Redemption',
          path: '/transactions/redemption',
          permissions: ['transactions.redemption'],
        },
        {
          id: 'sip',
          label: 'SIP',
          path: '/transactions/sip',
          permissions: ['transactions.sip'],
        },
      ],
    },
    {
      id: 'uploads',
      label: 'Bulk Uploads',
      icon: 'Upload',
      path: '/uploads',
      permissions: ['uploads.read'],
    },
    {
      id: 'reports',
      label: 'Reports',
      icon: 'FileText',
      permissions: ['reports.read'],
      children: [
        {
          id: 'commission-reports',
          label: 'Commission Reports',
          path: '/reports/commission',
          permissions: ['reports.commission'],
        },
        {
          id: 'client-reports',
          label: 'Client Reports',
          path: '/reports/clients',
          permissions: ['reports.clients'],
        },
        {
          id: 'transaction-reports',
          label: 'Transaction Reports',
          path: '/reports/transactions',
          permissions: ['reports.transactions'],
        },
      ],
    },
  ],
  'Transfer Agency': [
    {
      id: 'dashboard',
      label: 'Dashboard',
      icon: 'Home',
      path: '/dashboard',
      permissions: ['dashboard.read'],
    },
    {
      id: 'registry',
      label: 'Registry Operations',
      icon: 'Database',
      permissions: ['registry.read'],
      children: [
        {
          id: 'folios',
          label: 'Folio Management',
          path: '/registry/folios',
          permissions: ['folios.read'],
        },
        {
          id: 'units',
          label: 'Unit Reconciliation',
          path: '/registry/units',
          permissions: ['units.read'],
        },
        {
          id: 'dividends',
          label: 'Dividend Processing',
          path: '/registry/dividends',
          permissions: ['dividends.read'],
        },
      ],
    },
    {
      id: 'transactions',
      label: 'Transaction Processing',
      icon: 'CreditCard',
      path: '/transactions',
      permissions: ['transactions.read'],
    },
    {
      id: 'reconciliation',
      label: 'Reconciliation',
      icon: 'CheckSquare',
      path: '/reconciliation',
      permissions: ['reconciliation.read'],
    },
    {
      id: 'reports',
      label: 'Reports',
      icon: 'FileText',
      permissions: ['reports.read'],
      children: [
        {
          id: 'nav-reports',
          label: 'NAV Reports',
          path: '/reports/nav',
          permissions: ['reports.nav'],
        },
        {
          id: 'settlement-reports',
          label: 'Settlement Reports',
          path: '/reports/settlement',
          permissions: ['reports.settlement'],
        },
        {
          id: 'regulatory-reports',
          label: 'Regulatory Reports',
          path: '/reports/regulatory',
          permissions: ['reports.regulatory'],
        },
      ],
    },
  ],
};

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
  
  // Mock user data - in real app, fetch from database
  const mockUsers = [
    {
      id: '1',
      licenseType: 'AMC',
      roles: ['admin', 'checker'],
      permissions: ['dashboard.read', 'masters.read', 'investors.read', 'amc.read', 'schemes.read', 'distributors.read', 'transactions.read', 'transactions.purchase', 'transactions.redemption', 'transactions.sip', 'transactions.switch', 'uploads.read', 'approvals.read', 'reports.read', 'reports.investors', 'reports.transactions', 'reports.amc', 'reports.regulatory', 'settings.read', 'users.read', 'system.config', 'audit.read'],
    },
    {
      id: '2',
      licenseType: 'Distributor',
      roles: ['maker'],
      permissions: ['dashboard.read', 'investors.read', 'transactions.read', 'transactions.purchase', 'transactions.redemption', 'transactions.sip', 'uploads.read', 'reports.read', 'reports.commission', 'reports.clients', 'reports.transactions'],
    },
  ];

  return mockUsers.find(u => u.id === userId) || null;
};

// Filter menu items based on user permissions
const filterMenuByPermissions = (items: MenuItem[], userPermissions: string[]): MenuItem[] => {
  return items.filter(item => {
    // Check if user has required permissions for this item
    if (item.permissions && !item.permissions.some(perm => userPermissions.includes(perm))) {
      return false;
    }

    // Recursively filter children
    if (item.children) {
      item.children = filterMenuByPermissions(item.children, userPermissions);
      // Remove parent if no children remain
      if (item.children.length === 0) {
        return false;
      }
    }

    return true;
  });
};

export const handleGetMenuItems: RequestHandler = (req, res) => {
  try {
    const user = getUserFromToken(req.headers.authorization);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Unauthorized'
      });
    }

    // Get menu items for user's license type
    const licenseMenuItems = mockMenuItems[user.licenseType] || [];
    
    // Filter menu items based on user permissions
    const filteredMenu = filterMenuByPermissions([...licenseMenuItems], user.permissions);

    res.json({
      success: true,
      data: filteredMenu
    });
  } catch (error) {
    console.error('Get menu items error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch menu items'
    });
  }
};

export const handleGetPermissions: RequestHandler = (req, res) => {
  try {
    const user = getUserFromToken(req.headers.authorization);
    
    if (!user) {
      return res.status(401).json({
        success: false,
        message: 'Unauthorized'
      });
    }

    res.json({
      success: true,
      data: user.permissions
    });
  } catch (error) {
    console.error('Get permissions error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to fetch permissions'
    });
  }
};

export const handleGetBreadcrumb: RequestHandler = (req, res) => {
  try {
    const { path } = req.query;
    
    if (!path) {
      return res.status(400).json({
        success: false,
        message: 'Path parameter is required'
      });
    }

    // Generate breadcrumb based on path
    const pathSegments = (path as string).split('/').filter(Boolean);
    const breadcrumb = [
      { label: 'Home', path: '/dashboard' }
    ];

    // Map path segments to breadcrumb items
    let currentPath = '';
    pathSegments.forEach(segment => {
      currentPath += `/${segment}`;
      
      // Map common paths to readable labels
      const labelMap: Record<string, string> = {
        'masters': 'Masters',
        'investors': 'Investors',
        'amc': 'AMC',
        'schemes': 'Schemes',
        'transactions': 'Transactions',
        'purchase': 'Purchase',
        'redemption': 'Redemption',
        'sip': 'SIP',
        'uploads': 'File Uploads',
        'approvals': 'Approvals',
        'reports': 'Reports',
        'settings': 'Settings',
      };

      const label = labelMap[segment] || segment.charAt(0).toUpperCase() + segment.slice(1);
      breadcrumb.push({
        label,
        path: currentPath
      });
    });

    res.json({
      success: true,
      data: breadcrumb
    });
  } catch (error) {
    console.error('Get breadcrumb error:', error);
    res.status(500).json({
      success: false,
      message: 'Failed to generate breadcrumb'
    });
  }
};
