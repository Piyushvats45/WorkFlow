import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import api from "../services/api";

const ProjectDetails = () => {
    const { projectId } = useParams();
    const navigate = useNavigate();
    const user = JSON.parse(localStorage.getItem("user"));

    const [project, setProject] = useState(null);
    const [issues, setIssues] = useState([]);

    const [projectName, setProjectName] = useState("");
    const [projectDescription, setProjectDescription] = useState("");

    useEffect(() => {
        const fetchProject = async () => {
            try {
                const projectResponse = await api.get(`/projects/${projectId}`);
                setProject(projectResponse.data);
                setProjectName(projectResponse.data.name);
                setProjectDescription(projectResponse.data.description || "");

                const issuesResponse = await api.get(
                    `/issues/project/${projectId}`
                );
                setIssues(issuesResponse.data);
            } catch (error) {
                console.error("Failed to fetch project:", error);
            }
        };

        fetchProject();
    }, [projectId]);

    if (!project) {
        return <p className="p-8">Loading...</p>;
    }

    const handleUpdateProject = async () => {
        try {
            const response = await api.put(`/projects/${projectId}`, {
                name: projectName,
                description: projectDescription,
            });

            setProject(response.data);
            setProjectName(response.data.name);
            setProjectDescription(response.data.description || "");

            alert("Project updated successfully");
        } catch (error) {
            console.error("Failed to update project:", error);

            if (error.response?.status === 403) {
                alert("You are not allowed to update this project.");
            } else {
                alert("Failed to update project.");
            }
        }
    };

    const handleDeleteProject = async () => {
        if (!window.confirm("Are you sure you want to delete this project?")) {
            return;
        }

        try {
            await api.delete(`/projects/${projectId}`);

            navigate("/dashboard");
        } catch (error) {
            console.error("Failed to delete project:", error);

            if (error.response?.status === 403) {
                alert("You are not allowed to delete this project.");
            } else if (error.response?.status === 409) {
                alert("Project cannot be deleted because it contains issues.");
            } else {
                alert("Failed to delete project.");
            }
        }
    };

    return (
        <div className="min-h-screen bg-gray-100 p-8">
            <button
                onClick={() => navigate("/dashboard")}
                className="mb-6 text-blue-600 hover:text-blue-800 font-medium"
            >
                ← Back to Dashboard
            </button>
            <input
                type="text"
                value={projectName}
                onChange={(e) => setProjectName(e.target.value)}
                className="w-full text-3xl font-bold text-gray-900 border-b border-gray-300 focus:outline-none focus:border-blue-500"
            />

            <textarea
                value={projectDescription}
                onChange={(e) => setProjectDescription(e.target.value)}
                rows="3"
                className="w-full mt-4 border border-gray-300 rounded-lg p-3 text-gray-600 focus:outline-none focus:ring-2 focus:ring-blue-500"
            />

            <p className="text-sm text-gray-400 mt-4">
                Owner: {project.ownerName}
            </p>

            <div className="flex gap-3">
                {user?.role !== "DEVELOPER" && (
                    <button
                        onClick={handleUpdateProject}
                        className="mt-6 bg-blue-600 text-white px-5 py-2 rounded-lg hover:bg-blue-700 transition"
                    >
                        Update Project
                    </button>
                )}

                {user?.role !== "DEVELOPER" && (
                    <button
                        onClick={handleDeleteProject}
                        className="mt-6 bg-red-600 text-white px-5 py-2 rounded-lg hover:bg-red-700 transition"
                    >
                        Delete Project
                    </button>
                )}
            </div>

            <div className="flex items-center justify-between mb-5">
                <h2 className="text-2xl font-bold text-gray-900">
                    Issues
                </h2>

                {user?.role !== "DEVELOPER" && (
                    <button
                        onClick={() =>
                            navigate(`/dashboard/projects/${projectId}/issues/create`)
                        }
                        className="bg-blue-600 text-white px-4 py-2 rounded-lg hover:bg-blue-700 transition"
                    >
                        + Create Issue
                    </button>
                )}
            </div>

            <div className="space-y-4">
                {issues.map((issue) => (
                    <div
                        key={issue.id}
                        onClick={() =>
                            navigate(`/dashboard/projects/${projectId}/issues/${issue.id}`)
                        }
                        className="bg-white p-5 rounded-xl shadow cursor-pointer hover:shadow-md transition"
                    >
                        <h3 className="text-lg font-semibold text-gray-900">
                            {issue.title}
                        </h3>

                        <p className="text-gray-500 mt-1">
                            {issue.description}
                        </p>

                        <div className="flex gap-3 mt-4">
                            <span className="text-sm bg-gray-100 px-3 py-1 rounded-full">
                                {issue.status}
                            </span>

                            <span className="text-sm bg-gray-100 px-3 py-1 rounded-full">
                                {issue.priority}
                            </span>

                            <span className="text-sm text-gray-500">
                                Assigned to: {issue.assigneeName || "Unassigned"}
                            </span>
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}

export default ProjectDetails
