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

        const likeCountDivId = `like-count-div-${data.postId}`;
        const likeCountDiv = document.getElementById(likeCountDivId);
        if (data.likeCount > 0) {
            likeCountDiv.classList.remove('d-none');
        } else {
            likeCountDiv.classList.add('d-none');
        }

        const likeCountId = `like-count-${data.postId}`;
        const likeCount = document.getElementById(likeCountId);
        likeCount.textContent = data.likeCount;

        const likeButtonId = `like-btn-${data.postId}`;
        const likeButton = document.getElementById(likeButtonId);

        const likeButtonTextId = `like-btn-txt-${data.postId}`;
        const likeButtonText = document.getElementById(likeButtonTextId);
        likeButtonText.textContent = data.userHasReacted ? 'Liked' : 'Like';

        const likeButtonIconId = `like-btn-i-${data.postId}`;
        const likeButtonIcon = document.getElementById(likeButtonIconId);

        const reactionModalId = `post-reactions-${data.postId}`;
        const reactionModal = document.getElementById(reactionModalId);
        const currentUserReactElementId = `reaction-user-${data.currentUserId}`;

        let currentUserReactElement =
            reactionModal.querySelector(`#${currentUserReactElementId}`);

        if (data.userHasReacted) {
            likeButtonIcon.classList.remove('bi-hand-thumbs-up');
            likeButtonIcon.classList.add('bi-hand-thumbs-up-fill');
            likeButton.classList.remove('text-muted');
            likeButton.classList.add('text-primary');
            if (!currentUserReactElement) {
                currentUserReactElement = document.createElement('a');
                currentUserReactElement.setAttribute('id', currentUserReactElementId);
                currentUserReactElement.classList.add('list-group-item', 'list-group-item-action');
                currentUserReactElement.innerHTML = `
                                <i class="bi bi-hand-thumbs-up-fill text-primary me-2"></i>
                                <span>${data.userReactionName}</span>`;
                reactionModal.prepend(currentUserReactElement);
            }
        } else {
            likeButtonIcon.classList.remove('bi-hand-thumbs-up-fill');
            likeButtonIcon.classList.add('bi-hand-thumbs-up');
            likeButton.classList.remove('text-primary');
            likeButton.classList.add('text-muted');
            if (currentUserReactElement) {
                currentUserReactElement.remove();
            }
        }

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

