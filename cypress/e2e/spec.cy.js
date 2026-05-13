describe("Books app", () => {
  const email = "test@test.com";
  const password = "test";

  const realBooks = [
    {
      title: "1984",
      author: "George Orwell",
      description: "A dystopian novel about surveillance and loss of freedom.",
    },
    {
      title: "The Hobbit",
      author: "J. R. R. Tolkien",
      description: "Bilbo Baggins goes on an adventure with dwarves and a wizard.",
    },
    {
      title: "Pride and Prejudice",
      author: "Jane Austen",
      description: "A story about family, class, and love in Georgian England.",
    },
    {
      title: "The Great Gatsby",
      author: "F. Scott Fitzgerald",
      description: "A tragic story of ambition and the American Dream.",
    },
    {
      title: "To Kill a Mockingbird",
      author: "Harper Lee",
      description: "A novel about justice, empathy, and growing up in the American South.",
    },
  ];

  let imageFiles = [];
  let bookFiles = [];

  before(() => {
    getFilesFromFolder("books_images").then((files) => {
      imageFiles = files.filter((name) => /\.(png|jpg|jpeg|webp|gif)$/i.test(name));
    });

    getFilesFromFolder("books_files").then((files) => {
      bookFiles = files;
    });

    cy.then(() => {
      expect(imageFiles.length, "files in books_images").to.be.greaterThan(0);
      expect(bookFiles.length, "files in books_files").to.be.greaterThan(0);
    });
  });

  beforeEach(() => {
    cy.clearLocalStorage();
    cy.visit("/");
  });

  it("opens main page", () => {
    cy.contains("Books list").should("be.visible");
    cy.contains("button", "Log in").should("be.visible");
    cy.contains("Favorites").should("not.exist");
    cy.contains("button", "Add new").should("not.exist");
  });

  it("logs in", () => {
    login();

    cy.contains("button", "Log out").should("be.visible");
    cy.contains("Favorites").should("be.visible");
    cy.contains("button", "Add new").should("be.visible");
  });

  it("adds a book", () => {
    const book = createBookData(0);

    login();
    addBook(book);

    cy.contains(".card-title", book.title).should("be.visible");
    cy.contains(".card-text", book.author).should("be.visible");

    getBookCard(book.title).within(() => {
      cy.contains("button", "Add to favorite").should("be.visible");
    });
  });

  it("adds book to favorites", () => {
    const book = createBookData(1);

    login();
    addBook(book);

    getBookCard(book.title).within(() => {
      cy.contains("button", "Add to favorite").click();
      cy.contains("button", "Delete from favorite").should("be.visible");
    });
  });

  it("removes book from favorites", () => {
    const book = createBookData(2);

    login();
    addBook(book, true);

    getBookCard(book.title).within(() => {
      cy.contains("button", "Delete from favorite").click();
      cy.contains("button", "Add to favorite").should("be.visible");
    });
  });

  it("shows favorite book on Favorites page", () => {
    const book = createBookData(3);

    login();
    addBook(book, true);

    cy.contains("Favorites").click();

    cy.location("pathname").should("eq", "/favorites");
    cy.contains(".card-title", book.title).should("be.visible");
    cy.contains(".card-text", book.author).should("be.visible");
  });

  function login() {
    cy.contains("button", "Log in").click();

    cy.get(".modal-content").within(() => {
      cy.get("#mail").clear().type(email);
      cy.get("#pass").clear().type(password);
      cy.contains("button", "Submit").click();
    });

    cy.contains("button", "Log out", { timeout: 10000 }).should("be.visible");
  }

  function addBook(book, favorite = false) {
    cy.contains("button", "Add new").click();

    cy.get(".modal-content").within(() => {
      cy.get("#title").clear().type(book.title);
      cy.get("#description").clear().type(book.description);
      cy.get("#authors").clear().type(book.author);
      cy.get("input[name='fileCover'][type='file']").selectFile(
        {
          contents: book.coverPath,
          fileName: book.coverName,
        },
        { force: true },
      );
      cy.get("input[name='fileBook'][type='file']").selectFile(
        {
          contents: book.filePath,
          fileName: book.fileName,
        },
        { force: true },
      );

      if (favorite) {
        cy.get("#favorite").check({ force: true });
      }

      cy.contains("button", "Submit").click();
    });

    cy.contains(".card-title", book.title, { timeout: 10000 }).should("be.visible");
  }

  function getBookCard(title) {
    return cy.contains(".card-title", title).closest(".card");
  }

  function createBookData(index) {
    const item = realBooks[index % realBooks.length];
    const coverName = imageFiles[index % imageFiles.length];
    const fileName = bookFiles[index % bookFiles.length];

    return {
      title: item.title,
      author: item.author,
      description: item.description,
      coverName,
      fileName,
      coverPath: `books_images/${coverName}`,
      filePath: `books_files/${fileName}`,
    };
  }

  function getFilesFromFolder(folder) {
    const command =
      `node -e "const fs=require('fs');const path=require('path');const dir=path.join(process.cwd(),process.argv[1]);if(!fs.existsSync(dir)){console.log('[]');process.exit(0);}const files=fs.readdirSync(dir).filter((name)=>fs.statSync(path.join(dir,name)).isFile());console.log(JSON.stringify(files));" "${folder}"`;

    return cy.exec(command).then(({ stdout }) => {
      const value = stdout.trim();
      if (!value) return [];
      return JSON.parse(value);
    });
  }
});
