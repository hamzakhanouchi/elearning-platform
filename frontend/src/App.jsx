import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import Header from './components/Header';
import Footer from './components/Footer';
import Home from './pages/Home';
import Login from './pages/Login';
import Register from './pages/Register';
import Courses from './pages/Courses';
import CourseDetail from './pages/CourseDetail';
import StudentDashboard from './pages/StudentDashboard';
import TrainerDashboard from './pages/TrainerDashboard';
import AdminDashboard from './pages/AdminDashboard';
import PrivateRoute from './components/PrivateRoute';

function App() {
    const role = localStorage.getItem('role');
    return (
        <div className="d-flex flex-column min-vh-100">
            <Header />
            <main className="flex-grow-1">
                <Routes>
                    <Route path="/" element={<Home />} />
                    <Route path="/login" element={<Login />} />
                    <Route path="/register" element={<Register />} />
                    <Route path="/courses" element={<Courses />} />
                    <Route path="/courses/:id" element={<CourseDetail />} />
                    <Route path="/dashboard/student" element={<PrivateRoute allowedRoles={['STUDENT']}><StudentDashboard /></PrivateRoute>} />
                    <Route path="/dashboard/trainer" element={<PrivateRoute allowedRoles={['TRAINER','ADMIN']}><TrainerDashboard /></PrivateRoute>} />
                    <Route path="/dashboard/admin" element={<PrivateRoute allowedRoles={['ADMIN']}><AdminDashboard /></PrivateRoute>} />
                    <Route path="/dashboard" element={
                        role === 'STUDENT' ? <Navigate to="/dashboard/student" /> :
                            role === 'TRAINER' ? <Navigate to="/dashboard/trainer" /> :
                                role === 'ADMIN' ? <Navigate to="/dashboard/admin" /> :
                                    <Navigate to="/login" />
                    } />
                    <Route path="*" element={<Navigate to="/" />} />
                </Routes>
            </main>
            <Footer />
        </div>
    );
}

export default App;