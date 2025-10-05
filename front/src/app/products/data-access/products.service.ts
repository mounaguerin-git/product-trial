import {inject, Injectable, signal} from "@angular/core";
import {Product} from "./product.model";
import {HttpClient, HttpParams} from "@angular/common/http";
import {catchError, Observable, of, tap} from "rxjs";
import {Paginable} from "../../shared/models/paginable.model";

@Injectable({
  providedIn: "root"
})
export class ProductsService {

  private readonly http = inject(HttpClient);
  private readonly path = "/api/v1/products";

  private readonly _products = signal<Product[]>([]);
  private readonly _totalElements = signal<number>(0);
  private readonly _totalPages = signal<number>(0);

  public readonly products = this._products.asReadonly();
  public readonly totalElements = this._totalElements.asReadonly();
  public readonly totalPages = this._totalPages.asReadonly();


  public get(page: number = 0, size: number = 10, sort?: string): Observable<Paginable<Product>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    if (sort) {
      params = params.set('sort', sort);
    }

    return this.http.get<Paginable<Product>>(this.path, { params }).pipe(
      catchError(() => {
        const emptyResponse = {
          content: [],
          pageable: {
            pageNumber: page,
            pageSize: size,
            sort: {empty: !sort, sorted: !!sort, unsorted: !sort},
            offset: page * size,
            paged: true,
            unpaged: false,
          },
          last: true,
          totalElements: 0,
          totalPages: 0,
          numberOfElements: 0,
          first: page === 0,
          size: size,
          number: page,
          sort: {empty: !sort, sorted: !!sort, unsorted: !sort},
          empty: true,
        };

        return of(emptyResponse);
      }),
      tap(page => {
        this._products.set(page?.content);
        this._totalElements.set(page?.totalElements);
        this._totalPages.set(page?.totalPages);
      })
    );
  }

  public createOrUpdate(product: Product): Observable<boolean> {
    return this.http.post<boolean>(this.path, product).pipe(
      catchError(() => {
        return of(true);
      }),
      tap(() => this._products.update(products => [product, ...products])),
    );
  }

  public delete(productId: number): Observable<boolean> {
    return this.http.delete<boolean>(`${this.path}/${productId}`).pipe(
      catchError(() => {
        return of(true);
      }),
      tap(() => this._products.update(products => products.filter(product => product.id !== productId))),
    );
  }
}
