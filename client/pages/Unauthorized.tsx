import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { AlertCircle, ArrowLeft } from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';

export default function Unauthorized() {
  const navigate = useNavigate();

  const handleGoBack = () => {
    navigate(-1);
  };

  const handleGoToDashboard = () => {
    navigate('/dashboard');
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50 p-4">
      <Card className="w-full max-w-md">
        <CardHeader className="text-center space-y-2">
          <AlertCircle className="h-12 w-12 mx-auto text-red-500" />
          <CardTitle className="text-2xl font-bold">Access Denied</CardTitle>
          <p className="text-gray-500">
            You don't have permission to access this page.
          </p>
        </CardHeader>
        <CardContent className="space-y-4">
          <Alert variant="destructive">
            <AlertCircle className="h-4 w-4" />
            <AlertTitle>Unauthorized Access</AlertTitle>
            <AlertDescription>
              Your account doesn't have the required permissions to view this page.
              Please contact your system administrator if you believe this is an error.
            </AlertDescription>
          </Alert>

          <div className="flex flex-col space-y-2">
            <Button
              variant="outline"
              onClick={handleGoBack}
              className="w-full"
            >
              <ArrowLeft className="mr-2 h-4 w-4" />
              Go back
            </Button>
            <Button
              onClick={handleGoToDashboard}
              className="w-full"
            >
              Go to Dashboard
            </Button>
          </div>
          
          <div className="text-center text-sm text-gray-500 mt-4">
            Need help? Contact support@capvest.com
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
