document.addEventListener("DOMContentLoaded", function () {
    // Load header and footer dynamically using relative paths
    Promise.all([
        fetch("header.html").then(response => response.text()),
        fetch("footer.html").then(response => response.text())
    ])
    .then(([header, footer]) => {
        document.getElementById("header-placeholder").innerHTML = header;
        document.getElementById("footer-placeholder").innerHTML = footer;

        // After loading header/footer, setup search & course modal logic
        setupCourseSearch();
        setupCourseModals();
    })
    .catch(error => console.error("Error loading header or footer:", error));
});

// Function to activate the course search
function setupCourseSearch() {
    const searchInput = document.getElementById("course-search");

    if (!searchInput) return;

    searchInput.addEventListener("input", function () {
        const query = this.value.toLowerCase();
        const courses = document.querySelectorAll(".course-item");

        courses.forEach(course => {
            const courseName = course.getAttribute("data-course")?.toLowerCase() || "";
            course.style.display = courseName.includes(query) ? "block" : "none";
        });
    });

    console.log("Course search activated.");
}

// Function to load modal info when "Learn More" is clicked
function setupCourseModals() {
    const buttons = document.querySelectorAll(".learn-more-btn");

    if (buttons.length === 0) return;

    const modalTitle = document.getElementById("courseModalLabel");
    const modalBody = document.getElementById("courseDescription");

    if (!modalTitle || !modalBody) {
        console.warn("Modal elements not found.");
        return;
    }

    buttons.forEach(btn => {
        btn.addEventListener("click", function () {
            // Convert the course attribute to lower-case for matching
            const titleKey = btn.getAttribute("data-course")?.toLowerCase() || "course";
            const description = btn.getAttribute("data-description") || "";
  
            modalTitle.textContent = btn.getAttribute("data-course") || "Course";
            modalBody.innerHTML = `
                <p>${description}</p>
                <hr>
                <strong>Course Outline:</strong>
                ${moreDetails[titleKey] || "<p>Details coming soon.</p>"}
            `;
        });
    });
}

// Smooth scroll to courses section
document.addEventListener("DOMContentLoaded", function () {
  const exploreBtn = document.querySelector(".hero a[href='#courses']");
  if (exploreBtn) {
    exploreBtn.addEventListener("click", function (e) {
      e.preventDefault();
      const target = document.querySelector("#courses");
      if (target) {
        target.scrollIntoView({ behavior: "smooth" });
      }
    });
  }
});

// Show scroll when you scroll down
window.addEventListener("scroll", function () {
    const scrollBtn = document.getElementById("scrollToTop");
    if (!scrollBtn) return;
  
    if (window.scrollY > 300) {
      scrollBtn.style.display = "block";
    } else {
      scrollBtn.style.display = "none";
    }
  });
  
  // Return to the top
  document.addEventListener("DOMContentLoaded", function () {
    const scrollBtn = document.getElementById("scrollToTop");
    if (!scrollBtn) return;
  
    scrollBtn.addEventListener("click", function () {
      window.scrollTo({ top: 0, behavior: "smooth" });
    });
  });


  // Generate class for professor cards, its constructor, and the code to fetch professors from the databases and generate their cards
  document.addEventListener('DOMContentLoaded', function() {
    const container = document.getElementById('professorsContainer');
    if (!container) return;

    class Professor {
      constructor(name, expertise, description, image) {
        this.name = name;
        this.expertise = expertise;
        this.description = description;
        this.image = image || "https://png.pngtree.com/png-vector/20210129/ourlarge/pngtree-upload-avatar-by-default-png-image_2854358.jpg";
      }

      createCard() {
        return `
          <div class="col-md-4 mb-4">
            <div class="card">
              <img src="${this.image}" class="professor-image" alt="Professor Image">
                <div class="card-body">
                  <h5 class="card-title">${this.name}</h5>
                  <h6 class="card-subtitle mb-2 text-muted">${this.expertise}</h6>
                  <p class="card-text">${this.description}</p>
                </div>
              </div>
            </div>
        `;
      }
    }

    // Obtain Professors from Database
    fetch('/api/professors')
      .then(res => {
        if (!res.ok) throw new Error('Network response was not ok');
        return res.json();
      })
      .then(profs => {
        // Convert Objects to Instances
        const professors = profs.map(p => new Professor(p.name, p.expertise, p.description, p.image));
        // Generate Professor Cards & update the HTML
        container.innerHTML = professors.map(professor => professor.createCard()).join('');
      })
      .catch(err => console.error('Error loading additional professors:', err));
  });

  // Generate class for course Cards and its constructor
  document.addEventListener('DOMContentLoaded', function() {

    const courseModal = document.getElementById('courseModal');
    courseModal.addEventListener('show.bs.modal', function (event) {
      const btn = event.relatedTarget;
      courseModal.querySelector('.modal-title').textContent = btn.getAttribute('data-course');
      courseModal.querySelector('.modal-body').textContent = btn.getAttribute('data-description');
    });

    class Course {
      constructor(name, description, image, professor) {
        this.title = name;
        this.description = description;
        this.image = image || "https://images.1sticket.com/landing_page_20191025154517_603109.png";
        this.professor = professor || "Profesor desconocido";
        this.dataCourse = name;
      }

      generateHTML() {
        return `
          <div class="col-md-4 course-item" data-course="${this.title}">
            <div class="card mb-4 shadow-sm course-card">
              <img src="${this.image}" class="course-image" alt="${this.title} Course">
              <div class="card-body" style="position: relative; padding-bottom: 40px;">
                <h6 class="card-subtitle mb-2 text-muted">${this.professor ? this.professor.name : 'Sin profesor asignado'}</h6>
                <h5 class="card-title">${this.title}</h5>
                <p class="card-text">${this.description}</p>
                <button class="common-interactive-style learn-more-btn" style="position: absolute; bottom: 10px; left: 10px;"
                  data-bs-toggle="modal"
                  data-bs-target="#courseModal"
                  data-course="${this.title}">
                  Learn More
                </button>
              </div>
            </div>
          </div>`;
      }
    }

    // Course List [DELETE FOR DB INTEGRATION]
    /*
    const courses = [
      new Course("Web Development", "Learn to build modern websites from scratch using HTML, CSS, and JavaScript.", "https://www.susla.edu/assets/susla/images/WebDevelopmentImage.jpeg", "web development"),
      new Course("Graphic Design", "Master visual communication with courses in typography, color theory, and digital illustration.", "https://www.newperspectivestudio.co.za/wp-content/uploads/2020/07/graphic-design-courses-1.jpg", "graphic design"),
      new Course("Data Science", "Explore data analysis, machine learning, and statistical modeling through practical projects.", "https://www.oxfordinstitute.in/img/data-science-course.jpg", "data science"),
      new Course("Digital Marketing", "Learn online marketing strategies, SEO, social media advertising, and more.", "https://www.nextwebi.com/UploadImages/Digital-Marketing-Course-Syllabus,-Benefits,-Eligibility,-Career,-Salary,-Qualifications-683027_big.png", "digital marketing"),
      new Course("Artificial Intelligence", "Discover the fundamentals of AI, from machine learning algorithms to deep neural networks.", "https://media.licdn.com/dms/image/v2/D4D12AQFoaqdDyJ4Pmg/article-cover_image-shrink_600_2000/article-cover_image-shrink_600_2000/0/1721646742780?e=2147483647&v=beta&t=5BDQhCkQmD3O54Lp6kWyhA6U4zyjCQ0lU-4muvWpQUE", "artificial intelligence"),
      new Course("Mobile Development", "Learn to create mobile applications for Android and iOS using the latest technologies.", "https://peaksolutions.edu.pk/wp-content/uploads/2015/06/MOBILE-APP-DEVELOPMENT.png", "mobile development"),
      new Course("Blockchain", "Learn the fundamentals of blockchain technology, its use in cryptocurrencies, and more.", "https://gsrinfotech.co.uk/wp-content/uploads/2024/08/Blockchain.png", "blockchain"),
      new Course("Cybersecurity", "Learn how to protect systems, networks, and applications from potential cyber attacks.", "https://iirfranking.com/courses/wp-content/uploads/2022/07/Cyber-Security.jpeg", "cybersecurity")
    ];*/

    const container = document.getElementById("course-container");
      if (!container) {
        return;
      }

    fetch('/api/courses')
      .then(res => {
        if (!res.ok) throw new Error('Network response was not ok');
          return res.json();
      })
      .then(dbCourses => {

      console.log("Datos obtenidos desde la API:", dbCourses);

      // Convert Objects to Instances
      const courses = dbCourses.map(c => new Course(c.name, c.description, c.image, c.professor));

      console.log("Generando cursos...");
      container.innerHTML = courses.map(course => course.generateHTML()).join('');

      setupCourseSearch();
      setupCourseModals();

      })
      .catch(err => console.error('Error loading courses:', err));

  });