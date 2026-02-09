import React, {useState, useEffect} from "react";
import DashboardLayout from "../layouts/DashboardLayout";
import API from "../services/api";

function ViewSchema () {
    const [schema, setSchema] = useState({});

    const containerStyle = {
        display: "flex",
        flexDirection: "column",
        margin: "auto",
        gap: "20px"
    };

    useEffect(() => {
        API.get("/api/schema")
            .then(res => {
                console.log(res);
                setSchema(res.data);
            })
            .catch(err => {
                console.error("Fetch Schema Error:", err.response?.status);
            });
    }, []);

    return (
        <DashboardLayout>
            <div style={containerStyle}>
                {Object.entries(schema).map(([tableName, schema]) => (
                    <>
                        <p><b>{tableName}</b></p>
                        {schema.map((field) => (
                            <p>{field.field};{field.type}</p>
                        ))}
                        <hr/>
                    </>
                ))}
            </div>
        </DashboardLayout>
    )
}

export default ViewSchema;