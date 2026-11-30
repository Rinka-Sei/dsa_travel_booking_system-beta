# Sample Rubric - Online Movie Rental System

| Criteria | Score | Rating | Explanation |
|:---|:---|:---|:---|
| **A. Program Design (25%)** | 25 | Solution well thought out | All 7 classes exist with clear roles. BST in MovieCatalog, hash table in CustomerRegistry, priority queue in RentalService. GUI, logic, and database code are separated. |
| | 15 | Partially planned out | Most classes exist, but responsibilities are mixed (e.g., SQL inside GUI code) or a data structure is in the wrong place. |
| | 5 | Ad hoc solution | Everything is in one or two files, with few or no separate classes. |
| **B. Program Execution (20%)** | 20 | Runs correctly | Whole flow works with no crashes (login, movie CRUD, customer CRUD, rent, return, reports, restart persistence, error cases). Errors show friendly messages. |
| | 12 | Half correct | About half of the steps work, with some crashes or wrong output. |
| | 4 | Mostly incorrect | It runs, but most functions give wrong results. |
| | 0 | Does not run | It does not compile or launch. |
| **C. Specification Satisfaction (25%)** | 25 | Fully satisfied | Essentially every item works: movie/customer CRUD, rent/return/availability, 3 reports, BST, hash table, priority queue, sorting, binary search, Swing, JDBC MySQL, exception handling. |
| | 15 | Many parts missing | For example, no priority queue, only Collections.sort used, or a report is missing. |
| | 5 | Not satisfied | A generic CRUD app that ignores the required data structures and algorithms. |
| **D. Coding Style (20%)** | 20 | Well-formatted, understandable | Consistent naming, proper indentation, short single-purpose methods, private fields with getters/setters, no duplicated code. |
| | 12 | Hard to follow in one reading | Long methods, repeated code, or inconsistent naming. |
| | 4 | Incomprehensible | Names like a1 or btn3, giant methods, no structure. |
| **E. GUI Design & Usability (10%)** | 10 | Clean and easy to use | 5-6 checklist items met. A first-time user can finish the whole flow unaided. |
| | 6 | Usable but rough | 3-4 items met. Some screens are cluttered or confusing. |
| | 4 | Hard to use | 1-2 items met. Components overlap and labels are missing. |
| | 0 | No GUI | Console only, or the GUI doesn't open. |
| **F. Extra Credit (up to 10%)** | 4 | Usefully extends the requirements | Late fees, ratings or reviews, admin and customer roles, a 'most rented' report. |
| | 3 | Particularly good algorithm | Self-balancing BST, custom hash function with collision handling, heap-based priority queue. |
| | 3 | Particularly well-written code | Generics, interfaces, MVC separation, custom exceptions. |

## E. GUI Checklist (count items met)

| # | Item | |
|:---|:---|:---|
| 1 | Clean setBounds layout, no overlapping or cut-off components. | |
| 2 | Clear navigation: login, then Movies, Customers, Rentals, Reports. | |
| 3 | Data shown in a JTable or JList, not the console. | |
| 4 | Easy input: dropdowns and action-labeled buttons. | |
| 5 | JOptionPane feedback for success and errors. | |
| 6 | Consistent look across screens. | |

---

**Passing is a raw score of 60, zero-based.**