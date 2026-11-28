package edu.kit.kastel.model;

public class Network {
    private User[] userList = null;
    private int userCount = 0;
    private int userCapacity = 0;
    private Post[] postList = null;
    private int postCount = 0;
    private int postCapacity = 0;
    private int nextPostId = 1;

    public Network(int userCapacity, int postCapacity) {
        this.userList = new User[userCapacity];
        this.userCapacity = userCapacity;
        this.postList = new Post[postCapacity];
        this.postCapacity = postCapacity;
    }

    public boolean addUser(User user) {
        if (this.findUser(user.getUsername()) != null) {
            return false;
        }
        if (this.userCount == this.userCapacity) {
            return false;
        }

        this.userList[this.userCount] = user;
        this.userCount++;
        return true;
    }

    public User findUser(String username) {
        for (int i = 0; i < this.userCount; i++) {
            User user = this.userList[i]; // shouldn't be null

            if (user.getUsername().equalsIgnoreCase(username)) {
                return user;
            }
        }
        return null;
    }

    public Post addPost(User author, String text) {
        User authorFromUserList = this.findUser(author.getUsername());
        if (authorFromUserList == null) {
            return null;
        } // never trust the frontend

        if (this.postCount == this.postCapacity) {
            return null;
        }
        if (!Post.isValidText(text)) {
            return null;
        }

        Post newPost = new Post(this.nextPostId, authorFromUserList, text);
        this.postList[this.postCount] = newPost;
        this.postCount++;
        this.nextPostId++;

        return newPost;
    }

    public Post findPost(int id) {
        for (int i = 0; i < this.postCount; i++) {
            Post post = this.postList[i]; // shouldn't be null

            if (post.getId() == id) {
                return post;
            }
        }
        return null;
    }

    public boolean deletePost(int id) {
        boolean postFound = false;
        for (int i = 0; i < this.postCount; i++) {
            if (this.postList[i].getId() == id) {
                postFound = true;
            }
            if (postFound) {
                if (i != this.postCount - 1) {
                    this.postList[i] = this.postList[i + 1];
                } else {
                    this.postList[i] = null;
                }
            } // found, overwrite current post with the one after that
        }

        if (!postFound) {
            return false;
        } // id not found

        this.postCount--;
        return true;
    }

    public Post[] postsOf(User author) {
        User authorFromUserList = this.findUser(author.getUsername());
        if (authorFromUserList == null) {
            return null;
        } // never trust the frontend

        Post[] postsOfAuthorListCache = new Post[this.postCapacity];
        int postsOfAuthorCount = 0;
        for (int i = 0; i < this.postCount; i++) {
            Post post = this.postList[i]; // shouldn't be null

            if (post.getAuthor().equals(authorFromUserList)) {
                postsOfAuthorListCache[postsOfAuthorCount] = post;
                postsOfAuthorCount++;
            }
        }

        Post[] postsOfAuthorList = new Post[postsOfAuthorCount];
        for (int i = 0; i < postsOfAuthorCount; i++) {
            postsOfAuthorList[i] = postsOfAuthorListCache[i];
        }

        return postsOfAuthorList;
    }

    public boolean isUserStorageFull() {
        return this.userCount >= this.userCapacity;
    }

    public boolean isPostStorageFull() {
        return this.postCount >= this.postCapacity;
    }
}
