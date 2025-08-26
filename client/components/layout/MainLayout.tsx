import React, { useState, useEffect } from 'react';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '@/hooks/useAuth';
import { Button } from '@/components/ui/button';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Badge } from '@/components/ui/badge';
import {
  Sheet,
  SheetContent,
  SheetTrigger,
} from '@/components/ui/sheet';
import {
  Bell,
  User,
  LogOut,
  Settings,
  Menu,
  Shield,
  ChevronDown,
  Home,
  Users,
  Building2,
  CreditCard,
  FileText,
  Upload,
  CheckSquare,
  BarChart3,
} from 'lucide-react';
import { cn } from '@/lib/utils';
import { ERole, type MenuItem, type Notification } from '@shared/types';
import { notificationsApi } from '@/lib/apiClient';

interface MainLayoutProps {
  children?: React.ReactNode;
}

export const MainLayout: React.FC<MainLayoutProps> = ({ children }) => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const [menuItems, setMenuItems] = useState<MenuItem[]>([]);
  
  // Get user roles or default to empty array
  const userRoles = user?.roles || [];

  useEffect(() => {
    if (!user) {
      navigate('/login');
      return;
    }
    
    const fetchNotifications = async () => {
      try {
        const data = await notificationsApi.getNotifications();
        setNotifications(data);
      } catch (error) {
        console.error('Error fetching notifications:', error);
      }
    };

    const setupMenuItems = () => {
      const baseMenuItems: MenuItem[] = [
        { 
          id: 'dashboard', 
          label: 'Dashboard', 
          icon: <Home className="h-5 w-5" />, 
          path: '/dashboard',
          roles: [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN, ERole.ROLE_VIEWER]
        },
      ];

      // Masters menu - visible to MAKER, CHECKER, and SYS_ADMIN
      if (userRoles.some(role => [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN].includes(role as ERole))) {
        baseMenuItems.push({
          id: 'masters',
          label: 'Masters',
          icon: <Users className="h-5 w-5" />,
          path: '/masters',
          roles: [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN],
          children: [
            { 
              id: 'investors', 
              label: 'Investors', 
              path: '/masters/investors',
              roles: [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN]
            },
            { 
              id: 'products', 
              label: 'Products', 
              path: '/masters/products',
              roles: [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN]
            },
            { 
              id: 'brokers', 
              label: 'Brokers', 
              path: '/masters/brokers',
              roles: [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN]
            },
          ]
        });
      }

      // Transactions - visible to MAKER and SYS_ADMIN
      if (userRoles.some(role => [ERole.ROLE_MAKER, ERole.ROLE_SYS_ADMIN].includes(role as ERole))) {
        baseMenuItems.push({
          id: 'transactions',
          label: 'Transactions',
          icon: <CreditCard className="h-5 w-5" />,
          path: '/transactions',
          roles: [ERole.ROLE_MAKER, ERole.ROLE_SYS_ADMIN]
        });
      }

      // Uploads - visible to MAKER and SYS_ADMIN
      if (userRoles.some(role => [ERole.ROLE_MAKER, ERole.ROLE_SYS_ADMIN].includes(role as ERole))) {
        baseMenuItems.push({
          id: 'uploads',
          label: 'File Uploads',
          icon: <Upload className="h-5 w-5" />,
          path: '/uploads',
          roles: [ERole.ROLE_MAKER, ERole.ROLE_SYS_ADMIN]
        });
      }

      // Approvals - visible to CHECKER and SYS_ADMIN
      if (userRoles.some(role => [ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN].includes(role as ERole))) {
        baseMenuItems.push({
          id: 'approvals',
          label: 'Approvals',
          icon: <CheckSquare className="h-5 w-5" />,
          path: '/approvals',
          roles: [ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN]
        });
      }

      // Reports - visible to all authenticated users
      baseMenuItems.push({
        id: 'reports',
        label: 'Reports',
        icon: <BarChart3 className="h-5 w-5" />,
        path: '/reports',
        roles: [ERole.ROLE_MAKER, ERole.ROLE_CHECKER, ERole.ROLE_SYS_ADMIN, ERole.ROLE_VIEWER]
      });

      // Admin menu - only for SYS_ADMIN
      if (userRoles.includes(ERole.ROLE_SYS_ADMIN)) {
        baseMenuItems.push({
          id: 'admin',
          label: 'Administration',
          icon: <Shield className="h-5 w-5" />,
          path: '/admin',
          roles: [ERole.ROLE_SYS_ADMIN],
          children: [
            { 
              id: 'users', 
              label: 'User Management', 
              path: '/admin/users',
              roles: [ERole.ROLE_SYS_ADMIN]
            },
            { 
              id: 'roles', 
              label: 'Role Management', 
              path: '/admin/roles',
              roles: [ERole.ROLE_SYS_ADMIN]
            },
            { 
              id: 'system', 
              label: 'System Settings', 
              path: '/admin/settings',
              roles: [ERole.ROLE_SYS_ADMIN]
            },
          ]
        });
      }

      // Filter menu items based on user roles
      const filteredMenuItems = filterMenuItemsByRole(baseMenuItems, userRoles);
      setMenuItems(filteredMenuItems);
    };

    const filterMenuItemsByRole = (items: MenuItem[], roles: string[]): MenuItem[] => {
      return items.filter(item => {
        // If no roles are specified, show the item (for backward compatibility)
        if (!item.roles) return true;
        
        // Check if user has any of the required roles
        const hasRequiredRole = item.roles.some(role => roles.includes(role));
        
        // If the item has children, filter them as well
        if (item.children) {
          const filteredChildren = filterMenuItemsByRole(item.children, roles);
          return hasRequiredRole && filteredChildren.length > 0;
        }
        
        return hasRequiredRole;
      });
    };

    fetchNotifications();
    setupMenuItems();
  }, [user, userRoles]);

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const getIcon = (iconName: string) => {
    const icons: Record<string, React.ComponentType<any>> = {
      Home,
      Users,
      Building2,
      CreditCard,
      FileText,
      Upload,
      CheckSquare,
      BarChart3,
    };
    
    const IconComponent = icons[iconName] || Home;
    return <IconComponent className="h-4 w-4" />;
  };

  const renderMenuItem = (item: MenuItem, level = 0) => {
    const isActive = location.pathname === item.path || 
      (item.children && item.children.some(child => location.pathname === child.path));

    if (item.children && item.children.length > 0) {
      return (
        <div key={item.id} className="space-y-1">
          <div className={cn(
            'flex items-center px-3 py-2 text-sm font-medium rounded-md',
            'text-capvest-gray hover:bg-capvest-blue-light hover:text-capvest-blue',
            isActive && 'bg-capvest-blue-light text-capvest-blue'
          )}>
            {item.icon && getIcon(item.icon)}
            <span className="ml-3">{item.label}</span>
            <ChevronDown className="ml-auto h-4 w-4" />
          </div>
          <div className="ml-6 space-y-1">
            {item.children.map(child => renderMenuItem(child, level + 1))}
          </div>
        </div>
      );
    }

    return (
      <button
        key={item.id}
        onClick={() => {
          if (item.path) {
            navigate(item.path);
            setSidebarOpen(false);
          }
        }}
        className={cn(
          'w-full flex items-center px-3 py-2 text-sm font-medium rounded-md text-left',
          'text-capvest-gray hover:bg-capvest-blue-light hover:text-capvest-blue transition-colors',
          isActive && 'bg-capvest-blue text-white',
          level > 0 && 'ml-4'
        )}
      >
        {item.icon && getIcon(item.icon)}
        <span className="ml-3">{item.label}</span>
      </button>
    );
  };

  const Sidebar = ({ className }: { className?: string }) => (
    <div className={cn('flex flex-col h-full', className)}>
      <div className="flex items-center px-6 py-4 border-b">
        <Shield className="h-8 w-8 text-capvest-blue" />
        <div className="ml-3">
          <h1 className="text-xl font-bold text-capvest-blue">CapVest</h1>
          <p className="text-xs text-capvest-gray">Mutual Fund Core System</p>
        </div>
      </div>
      
      <nav className="flex-1 px-4 py-6 space-y-2 overflow-y-auto">
        {menuItems.map(item => renderMenuItem(item))}
      </nav>
      
      <div className="px-4 py-4 border-t">
        <div className="flex items-center space-x-3 p-3 rounded-lg bg-capvest-blue-light">
          <div className="w-8 h-8 bg-capvest-blue rounded-full flex items-center justify-center">
            <User className="h-4 w-4 text-white" />
          </div>
          <div className="flex-1 min-w-0">
            <p className="text-sm font-medium text-capvest-blue truncate">
              {user?.firstName} {user?.lastName}
            </p>
            <p className="text-xs text-capvest-gray truncate">{user?.licenseType}</p>
          </div>
        </div>
      </div>
    </div>
  );

  if (!user) return null;

  return (
    <div className="h-screen flex bg-gray-50">
      {/* Desktop Sidebar */}
      <div className="hidden lg:flex lg:flex-shrink-0">
        <div className="w-64 bg-white border-r border-gray-200">
          <Sidebar />
        </div>
      </div>

      {/* Mobile Sidebar */}
      <Sheet open={sidebarOpen} onOpenChange={setSidebarOpen}>
        <SheetContent side="left" className="w-64 p-0">
          <Sidebar />
        </SheetContent>
      </Sheet>

      {/* Main Content */}
      <div className="flex-1 flex flex-col overflow-hidden">
        {/* Header */}
        <header className="bg-white border-b border-gray-200 px-6 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <Button
                variant="ghost"
                size="sm"
                className="lg:hidden"
                onClick={() => setSidebarOpen(true)}
              >
                <Menu className="h-5 w-5" />
              </Button>
              
              <div>
                <h2 className="text-lg font-semibold text-foreground">
                  {location.pathname === '/dashboard' ? 'Dashboard' : 
                   location.pathname.split('/').pop()?.charAt(0).toUpperCase() + 
                   location.pathname.split('/').pop()?.slice(1) || 'CapVest'}
                </h2>
                <p className="text-sm text-capvest-gray">
                  Welcome back, {user.firstName}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-4">
              {/* Notifications */}
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="sm" className="relative">
                    <Bell className="h-5 w-5" />
                    {notifications.length > 0 && (
                      <Badge className="absolute -top-1 -right-1 h-5 w-5 p-0 flex items-center justify-center bg-red-500">
                        {notifications.length}
                      </Badge>
                    )}
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end" className="w-80">
                  <div className="p-2 font-medium border-b">Notifications</div>
                  {notifications.length === 0 ? (
                    <div className="p-4 text-center text-gray-500">
                      No new notifications
                    </div>
                  ) : (
                    notifications.slice(0, 5).map((notification) => (
                      <DropdownMenuItem key={notification.id} className="p-3">
                        <div>
                          <p className="font-medium">{notification.title}</p>
                          <p className="text-sm text-gray-500">{notification.message}</p>
                        </div>
                      </DropdownMenuItem>
                    ))
                  )}
                </DropdownMenuContent>
              </DropdownMenu>

              {/* User Menu */}
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="sm" className="flex items-center gap-2">
                    <div className="w-8 h-8 bg-capvest-blue rounded-full flex items-center justify-center">
                      <User className="h-4 w-4 text-white" />
                    </div>
                    <div className="text-left hidden md:block">
                      <p className="font-medium text-sm">{user.firstName} {user.lastName}</p>
                      <p className="text-xs text-gray-500 truncate max-w-[120px]">
                        {user.roles?.map(role => role.split('_').pop())?.join(', ')}
                      </p>
                    </div>
                    <ChevronDown className="h-4 w-4" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end" className="w-64">
                  <div className="p-4 border-b">
                    <div className="flex items-center gap-3">
                      <div className="w-10 h-10 bg-capvest-blue/10 rounded-full flex items-center justify-center">
                        <User className="h-5 w-5 text-capvest-blue" />
                      </div>
                      <div>
                        <p className="font-medium">{user.firstName} {user.lastName}</p>
                        <p className="text-sm text-gray-500 truncate">{user.email}</p>
                      </div>
                    </div>
                    
                    {/* User Roles */}
                    <div className="mt-3 flex flex-wrap gap-1">
                      {user.roles?.map((role, index) => (
                        <Badge 
                          key={index} 
                          variant={role === ERole.ROLE_SYS_ADMIN ? 'default' : 'secondary'}
                          className="text-xs"
                        >
                          {role.split('_').pop()}
                        </Badge>
                      ))}
                    </div>
                  </div>
                  
                  <DropdownMenuSeparator />
                  
                  {/* Profile Settings */}
                  <DropdownMenuItem 
                    className="cursor-pointer"
                    onClick={() => navigate('/profile')}
                  >
                    <User className="mr-2 h-4 w-4" />
                    <span>Profile Settings</span>
                  </DropdownMenuItem>
                  
                  <DropdownMenuItem 
                    className="cursor-pointer"
                    onClick={() => navigate('/settings')}
                  >
                    <Settings className="mr-2 h-4 w-4" />
                    <span>Account Settings</span>
                  </DropdownMenuItem>
                  
                  <DropdownMenuSeparator />
                  
                  {/* Logout */}
                  <DropdownMenuItem 
                    className="cursor-pointer text-red-600 focus:text-red-600 focus:bg-red-50"
                    onClick={handleLogout}
                  >
                    <LogOut className="mr-2 h-4 w-4" />
                    <span>Log out</span>
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </div>
          </div>
        </header>

        {/* Main Content Area */}
        <main className="flex-1 overflow-y-auto p-6">
          {children || <Outlet />}
        </main>
      </div>
    </div>
  );
};
