import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../services/api";
import Navbar from "../components/Navbar";

const Dashboard = () => {
    const navigate = useNavigate();
    const [projects, setProjects] = useState([]);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        const fetchProjects = async () => {
            try {
                const response = await api.get("/projects");
                setProjects(response.data);
            } catch (error) {
                console.error("Failed to fetch projects:", error);
            } finally {
                setLoading(false);
            }
        };

        fetchProjects();
    }, []);
    return (
        <div className="min-h-screen bg-gray-100">
            <Navbar />
            <div className="p-8">
                <h1 className="text-3xl font-bold text-gray-900">
                    WorkFlow Dashboard
                </h1>

                <p className="text-gray-500 mt-2 mb-8">
                    Your projects
                </p>

                {loading ? (
                    <p className="text-gray-500">Loading projects...</p>
                ) : projects.length === 0 ? (
                    <p className="text-gray-500">No projects found.</p>
                ) : (
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                        {projects.map((project) => (
                            <div
                                key={project.id}
                                className="bg-white p-6 rounded-xl shadow"
                            >
                                <h2 className="text-xl font-semibold">
                                    {project.name}
                                </h2>

                                <p className="text-gray-500 mt-2">
                                    {project.description}
                                </p>

                                <p className="text-sm text-gray-400 mt-4">
                                    Owner: {project.ownerName}
                                </p>
                                <p className="text-sm text-gray-500 mt-2">
                                    Issues: {project.issueCount}
                                </p>
                                <button
                                    onClick={() => navigate(`/dashboard/projects/${project.id}`)}
                                    className="mt-5 w-full bg-blue-600 text-white py-2 rounded-lg hover:bg-blue-700 transition"
                                >
                                    View Project
                                </button>
                            </div>
                        ))}
                    </div>
                )}



            </div>
        </div>
    )
}

export default Dashboard
