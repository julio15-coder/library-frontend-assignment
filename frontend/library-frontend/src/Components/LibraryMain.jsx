import { useState } from "react";
import LibraryButton from "./LibraryButton";

const books = [
  { code: "seng1", name: "software engineering", price: 100 },
  { code: "math1", name: "math eng", price: 200 },
  { code: "fin1", name: "finance eng", price: 400 },
];

function LibraryMain() {
  const [count, setCount] = useState(0);

  function incrementNumber() {
    const newCount = count + 1;
    setCount(newCount);
    console.log("This is the increment value " + newCount);
  }

  const totalPrice = books.reduce((sum, book) => sum + book.price, 0);

  return (
    <main>
      <h2>The list of available books</h2>
      {books.length > 0 ? (
        <ul>
          {books.map((book) => (
            <li key={book.code}>
              {book.code} - {book.name} - ${book.price}
            </li>
          ))}
        </ul>
      ) : (
        <p>No books available.</p>
      )}

      {books.length > 0 && (
        <p>The total price for {books.length} books is ${totalPrice}</p>
      )}

      <LibraryButton buttonLabel="Increment" buttonAction={incrementNumber} />
      <p>Increment value is {count}</p>
    </main>
  );
}

export default LibraryMain;