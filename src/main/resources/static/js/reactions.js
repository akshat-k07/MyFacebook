function postReaction(postId, reactionType) {
    const url='/reactions';
    const data = { postId: postId, reactionType: reactionType };
    fetch(url, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(data)
    })
    .then(response => {
              // 1. Check response ok
              if (!response.ok || response.status === 204) return null;
              // 2. Browser converts JSON string into a JavaScript Object
              return response.json();
          })
    .then(data => {
        console.log(data);
        const likeCountId = `like-count-${data.postId}`;
        const likeCount = document.getElementById(likeCountId);
        likeCount.textContent = data.likeCount;

        const likeButtonId = `like-btn-${data.postId}`;
        const likeButton = document.getElementById(likeButtonId);
        likeButton.textContent = data.userHasReacted ? 'Unlike' : 'Like';

    })
    .catch(error => console.error("Could not process reaction:", error)
    );
}

function handleReactionClick(event) {
    const button = event.currentTarget;
    console.log("The button works");

    // 1. Read the data-post-id attribute
    const postId = button.getAttribute('data-post-id');
    console.log(postId);
    // 2. Read the data-reaction-type attribute
    const reactionType = button.getAttribute('data-reaction-type');
    console.log(reactionType);

    postReaction(postId, reactionType);
}

const reactionButtons = document.querySelectorAll('.react-btn');
reactionButtons.forEach(button => {
        button.addEventListener('click', handleReactionClick);
    });

