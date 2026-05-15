import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';

function Courses() {
    const [courses, setCourses] = useState([]);
    const [keyword, setKeyword] = useState('');
    useEffect(() => {
        api.get('/courses').then(res => setCourses(res.data)).catch(console.error);
    }, []);
    const search = (e) => {
        e.preventDefault();
        api.get(`/courses/search?keyword=${keyword}`).then(res => setCourses(res.data)).catch(console.error);
    };
    return (
        <div className="container mt-4">
            <h1 className="mb-4">Tous les cours</h1>
            <form onSubmit={search} className="row g-3 mb-4">
                <div className="col-md-10">
                    <input type="text" className="form-control" placeholder="Rechercher..." value={keyword} onChange={e => setKeyword(e.target.value)} />
                </div>
                <div className="col-md-2">
                    <button type="submit" className="btn btn-primary w-100">Rechercher</button>
                </div>
            </form>
            <div className="row">
                {courses.map(course => (
                    <div key={course.id} className="col-md-4 mb-4">
                        <div className="dashboard-card h-100">
                            <div className="card-body">
                                <h5 className="card-title">{course.title}</h5>
                                <p className="text-muted">{course.description?.substring(0, 100)}</p>
                                <Link to={`/courses/${course.id}`} className="btn btn-outline-primary">Détails</Link>
                            </div>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}

export default Courses;