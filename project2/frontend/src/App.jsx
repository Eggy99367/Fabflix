import React, { useEffect, useState } from 'react';
import Router from "./router";

function App() {
  // const [movies, setMovies] = useState([]);
  // const [loading, setLoading] = useState(true);
  //
  // useEffect(() => {
  //   fetch('/cs122b_project2_war_exploded/api/movies')
  //       .then(response => response.json())
  //       .then(data => {
  //         setMovies(data);
  //         setLoading(false);
  //       })
  //       .catch(error => {
  //         console.error("Error fetching movies:", error);
  //         setLoading(false);
  //       });
  // }, []);
  //
  // if (loading) return <div>loading movies...</div>;

  // return (
  //     <div>
  //       <h1>Top 20 Movies</h1>
  //       <table border="1">
  //         <thead>
  //         <tr>
  //           <th>Title</th>
  //           <th>Year</th>
  //           <th>Director</th>
  //           <th>Genres</th>
  //           <th>Rating</th>
  //         </tr>
  //         </thead>
  //         <tbody>
  //         {movies.map(movie => (
  //             <tr key={movie.id}>
  //               <td>{movie.title}</td>
  //               <td>{movie.year}</td>
  //               <td>{movie.director}</td>
  //               <td>{movie.genres}</td>
  //               <td>{movie.rating}</td>
  //             </tr>
  //         ))}
  //         </tbody>
  //       </table>
  //     </div>
  // );
    return (
        <Router></Router>
    );
};

export default App;