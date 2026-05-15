import React from 'react';
import { Navigate } from 'react-router-dom';

const PrivateRoute = ({ children, allowedRoles }) => {
    const token = localStorage.getItem('token');
    const role = localStorage.getItem('role');
    if (!token) return <Navigate to="/login" replace />;
    if (allowedRoles && !allowedRoles.includes(role)) {
        if (role === 'STUDENT') return <Navigate to="/dashboard/student" replace />;
        if (role === 'TRAINER') return <Navigate to="/dashboard/trainer" replace />;
        if (role === 'ADMIN') return <Navigate to="/dashboard/admin" replace />;
        return <Navigate to="/" replace />;
    }
    return children;
};

export default PrivateRoute;