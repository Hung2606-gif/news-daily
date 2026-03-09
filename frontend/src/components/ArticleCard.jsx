import { Link } from "react-router-dom";
import { descriptionPreview } from "../utils/articleContent";

const ArticleCard = ({ article }) => {
  const summary = article.summary || descriptionPreview(article, 140);

  return (
    <article className="article-card">
      <p className="story-kicker">{article.topic || "General"}</p>
      <h3>{article.title}</h3>
      <p>{summary}</p>
      <Link to={`/articles/${article.id}`} className="read-link">
        Read Story
      </Link>
    </article>
  );
};

export default ArticleCard;
