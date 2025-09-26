git stash

git checkout dev
git pull
git fetch --all --prune

git checkout release
git pull
git merge origin/dev
git push -f origin HEAD

git checkout dev
git merge origin/release
git push -f origin HEAD

git stash pop
